package adops.adops_hub.service.impl;

import adops.adops_hub.dto.SimulationResponse;
import adops.adops_hub.exception.ConflictException;
import adops.adops_hub.exception.InvalidFieldException;
import adops.adops_hub.exception.ResourceNotFoundException;
import adops.adops_hub.model.AutomationRule;
import adops.adops_hub.model.Client;
import adops.adops_hub.repository.AdAccountRepository;
import adops.adops_hub.repository.AutomationRuleRepository;
import adops.adops_hub.repository.ClientRepository;
import adops.adops_hub.repository.MetricSnapshotRepository;
import adops.adops_hub.service.RuleSimulationService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Clock;
import java.time.Instant;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.UUID;

@Slf4j
@Service
@RequiredArgsConstructor
public class RuleSimulationServiceImpl implements RuleSimulationService {

    private static final int DEFAULT_DAYS = 14;
    private static final int MAX_DAYS = 30;
    private static final int MAX_LISTED_FIRINGS = 500;

    private final AutomationRuleRepository ruleRepository;
    private final ClientRepository clientRepository;
    private final AdAccountRepository accountRepository;
    private final MetricSnapshotRepository snapshotRepository;
    private final Clock clock;

    @Override
    @Transactional
    public SimulationResponse simulate(UUID agencyId, UUID ruleId, Integer days) {
        int span = days == null ? DEFAULT_DAYS : days;
        if (span < 1 || span > MAX_DAYS) {
            throw new InvalidFieldException("days", "Must be between 1 and " + MAX_DAYS);
        }

        // Locked until the end of the transaction: an edit made meanwhile waits and then wins.
        AutomationRule rule = ruleRepository.findByIdAndAgencyIdForUpdate(ruleId, agencyId)
                .orElseThrow(() -> new ResourceNotFoundException("Rule", ruleId));
        Client client = clientRepository.findByIdAndAgencyId(rule.getClientId(), agencyId)
                .orElseThrow(() -> new ResourceNotFoundException("Client", rule.getClientId()));

        LocalDate to = LocalDate.now(clock.withZone(client.getTimezone()));
        LocalDate from = to.minusDays(span - 1L);
        // The first evaluated day needs windowDays - 1 earlier days to build its window.
        LocalDate dataFrom = from.minusDays(rule.getWindowDays() - 1L);

        List<RuleEvaluator.CampaignDay> rows = new ArrayList<>();
        for (UUID accountId : accountRepository.findIdsByAgencyIdAndClientId(agencyId, rule.getClientId())) {
            snapshotRepository.findAllByAdAccountIdAndAgencyIdAndMetricDateBetween(accountId, agencyId, dataFrom, to)
                    .forEach(m -> rows.add(new RuleEvaluator.CampaignDay(
                            m.getAdAccountId(), m.getCampaignExternalId(), m.getCampaignName(), m.getMetricDate(),
                            m.getSpend(), m.getImpressions(), m.getClicks(),
                            m.getConversions(), m.getConversionValue())));
        }

        RuleEvaluator.Evaluation evaluation = RuleEvaluator.evaluate(rule.getMetric(), rule.getOperator(),
                rule.getThreshold(), rule.getWindowDays(), rows, from, to);
        if (evaluation.evaluatedCampaignDays() == 0) {
            // A simulation over nothing proves nothing, so it is not recorded.
            throw new ConflictException("There are no metrics in this period to simulate on. "
                    + "Sync the client's ad accounts first");
        }

        Instant now = clock.instant();
        rule.setLastSimulatedAt(now);
        ruleRepository.saveAndFlush(rule);

        Set<String> campaigns = new HashSet<>();
        evaluation.firings().forEach(f -> campaigns.add(f.adAccountId() + "|" + f.campaignId()));
        List<SimulationResponse.Firing> listed = evaluation.firings().stream()
                .limit(MAX_LISTED_FIRINGS)
                .map(f -> new SimulationResponse.Firing(
                        f.adAccountId(), f.campaignId(), f.campaignName(), f.day(), f.value()))
                .toList();

        log.info("Rule simulated: id={}, from={}, to={}, evaluated={}, firings={}",
                ruleId, from, to, evaluation.evaluatedCampaignDays(), evaluation.firings().size());
        return new SimulationResponse(ruleId, from, to, rule.getWindowDays(),
                evaluation.evaluatedCampaignDays(), evaluation.firings().size(), campaigns.size(),
                evaluation.firings().size() > listed.size(), listed, now);
    }
}