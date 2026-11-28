package adops.adops_hub.service.impl;

import adops.adops_hub.dto.PageResponse;
import adops.adops_hub.dto.RuleCreateRequest;
import adops.adops_hub.dto.RuleResponse;
import adops.adops_hub.dto.RuleUpdateRequest;
import adops.adops_hub.enums.ComparisonOperator;
import adops.adops_hub.enums.RuleAction;
import adops.adops_hub.enums.RuleMetric;
import adops.adops_hub.enums.RuleMode;
import adops.adops_hub.exception.ConflictException;
import adops.adops_hub.exception.InvalidFieldException;
import adops.adops_hub.exception.ResourceNotFoundException;
import adops.adops_hub.mapper.RuleMapper;
import adops.adops_hub.model.AutomationRule;
import adops.adops_hub.repository.AutomationRuleRepository;
import adops.adops_hub.repository.ClientRepository;
import adops.adops_hub.service.RuleService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.UUID;

@Slf4j
@Service
@RequiredArgsConstructor
public class RuleServiceImpl implements RuleService {

    private final AutomationRuleRepository repository;
    private final ClientRepository clientRepository;
    private final RuleMapper mapper;

    @Override
    @Transactional
    public RuleResponse create(UUID agencyId, RuleCreateRequest request) {
        clientRepository.findByIdAndAgencyId(request.clientId(), agencyId)
                .orElseThrow(() -> new ResourceNotFoundException("Client", request.clientId()));
        validateDefinition(request.metric(), request.threshold(), request.action(), request.actionPercent());
        if (repository.existsByAgencyIdAndClientIdAndNameIgnoreCase(agencyId, request.clientId(), request.name())) {
            throw new ConflictException("A rule with this name already exists for this client");
        }

        AutomationRule rule = new AutomationRule();
        rule.setAgencyId(agencyId);
        rule.setClientId(request.clientId());
        applyDefinition(rule, request.name(), request.metric(), request.operator(), request.threshold(),
                request.windowDays(), request.action(), request.actionPercent());
        rule.setMode(RuleMode.DRY_RUN);
        rule.setEnabled(true);

        AutomationRule saved = repository.saveAndFlush(rule);
        log.info("Rule created: id={}, agencyId={}, clientId={}", saved.getId(), agencyId, saved.getClientId());
        return mapper.toResponse(saved);
    }

    @Override
    @Transactional(readOnly = true)
    public PageResponse<RuleResponse> findAll(UUID agencyId, UUID clientId, RuleMode mode, Pageable pageable) {
        Page<AutomationRule> page;
        if (clientId != null && mode != null) {
            page = repository.findAllByAgencyIdAndClientIdAndMode(agencyId, clientId, mode, pageable);
        } else if (clientId != null) {
            page = repository.findAllByAgencyIdAndClientId(agencyId, clientId, pageable);
        } else if (mode != null) {
            page = repository.findAllByAgencyIdAndMode(agencyId, mode, pageable);
        } else {
            page = repository.findAllByAgencyId(agencyId, pageable);
        }
        return PageResponse.from(page.map(mapper::toResponse));
    }

    @Override
    @Transactional(readOnly = true)
    public RuleResponse findById(UUID agencyId, UUID id) {
        return mapper.toResponse(getOwned(agencyId, id));
    }

    @Override
    @Transactional
    public RuleResponse update(UUID agencyId, UUID id, RuleUpdateRequest request) {
        AutomationRule rule = getOwned(agencyId, id);
        validateDefinition(request.metric(), request.threshold(), request.action(), request.actionPercent());
        if (repository.existsByAgencyIdAndClientIdAndNameIgnoreCaseAndIdNot(
                agencyId, rule.getClientId(), request.name(), id)) {
            throw new ConflictException("A rule with this name already exists for this client");
        }

        applyDefinition(rule, request.name(), request.metric(), request.operator(), request.threshold(),
                request.windowDays(), request.action(), request.actionPercent());
        // An edited rule is a different rule: the old simulation no longer proves anything.
        if (rule.getMode() != RuleMode.DRY_RUN) {
            log.info("Rule edited, back to DRY_RUN: id={}, previousMode={}", id, rule.getMode());
        }
        rule.setMode(RuleMode.DRY_RUN);
        rule.setLastSimulatedAt(null);

        return mapper.toResponse(repository.saveAndFlush(rule));
    }

    @Override
    @Transactional
    public RuleResponse changeMode(UUID agencyId, UUID id, RuleMode mode) {
        AutomationRule rule = getOwned(agencyId, id);
        if (rule.getMode() == mode) {
            return mapper.toResponse(rule);
        }
        if (mode.isLive()) {
            if (rule.getAction() == RuleAction.ALERT && mode == RuleMode.REQUIRES_APPROVAL) {
                throw new InvalidFieldException("mode", "A rule whose action is ALERT has nothing to approve");
            }
            if (rule.getLastSimulatedAt() == null) {
                throw new ConflictException("Run a simulation of this rule before taking it live");
            }
        }
        rule.setMode(mode);
        AutomationRule saved = repository.saveAndFlush(rule);
        log.info("Rule mode changed: id={}, mode={}", id, mode);
        return mapper.toResponse(saved);
    }

    @Override
    @Transactional
    public RuleResponse setEnabled(UUID agencyId, UUID id, boolean enabled) {
        AutomationRule rule = getOwned(agencyId, id);
        if (rule.isEnabled() != enabled) {
            rule.setEnabled(enabled);
            rule = repository.saveAndFlush(rule);
            log.info("Rule {}: id={}", enabled ? "enabled" : "disabled", id);
        }
        return mapper.toResponse(rule);
    }

    private AutomationRule getOwned(UUID agencyId, UUID id) {
        return repository.findByIdAndAgencyId(id, agencyId)
                .orElseThrow(() -> new ResourceNotFoundException("Rule", id));
    }

    private static void validateDefinition(RuleMetric metric, BigDecimal threshold,
                                           RuleAction action, BigDecimal actionPercent) {
        if (metric == RuleMetric.CTR && threshold.compareTo(BigDecimal.ONE) > 0) {
            throw new InvalidFieldException("threshold", "CTR is a fraction between 0 and 1 (0.02 means 2%)");
        }
        if (action.needsPercent() && actionPercent == null) {
            throw new InvalidFieldException("actionPercent", "Required when the action is " + action);
        }
        if (!action.needsPercent() && actionPercent != null) {
            throw new InvalidFieldException("actionPercent", "Only allowed for budget actions");
        }
    }

    private static void applyDefinition(AutomationRule rule, String name, RuleMetric metric,
                                        ComparisonOperator operator, BigDecimal threshold, int windowDays,
                                        RuleAction action, BigDecimal actionPercent) {
        rule.setName(name);
        rule.setMetric(metric);
        rule.setOperator(operator);
        rule.setThreshold(threshold.setScale(4, RoundingMode.HALF_UP));
        rule.setWindowDays(windowDays);
        rule.setAction(action);
        rule.setActionPercent(actionPercent == null ? null : actionPercent.setScale(2, RoundingMode.HALF_UP));
    }
}