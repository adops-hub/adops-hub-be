package adops.adops_hub.service.impl;

import adops.adops_hub.dto.CampaignMetricsResponse;
import adops.adops_hub.dto.DailySeriesResponse;
import adops.adops_hub.dto.MetricValues;
import adops.adops_hub.dto.MetricsSummaryResponse;
import adops.adops_hub.dto.PageResponse;
import adops.adops_hub.exception.InvalidFieldException;
import adops.adops_hub.exception.ResourceNotFoundException;
import adops.adops_hub.model.AdAccount;
import adops.adops_hub.model.Client;
import adops.adops_hub.repository.AdAccountRepository;
import adops.adops_hub.repository.ClientRepository;
import adops.adops_hub.repository.MetricSnapshotRepository;
import adops.adops_hub.repository.MetricSnapshotRepository.CampaignTotals;
import adops.adops_hub.repository.MetricSnapshotRepository.DailyTotals;
import adops.adops_hub.repository.MetricSnapshotRepository.Totals;
import adops.adops_hub.service.MetricQueryService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Clock;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.function.Function;

@Service
@RequiredArgsConstructor
public class MetricQueryServiceImpl implements MetricQueryService {

    private static final int MAX_RANGE_DAYS = 92;
    private static final int DEFAULT_RANGE_DAYS = 7;
    private static final String SORTABLE =
            "campaignName, spend, impressions, clicks, conversions, conversionValue, ctr, cpc, cpa, roas";

    private final AdAccountRepository accountRepository;
    private final ClientRepository clientRepository;
    private final MetricSnapshotRepository snapshotRepository;
    private final Clock clock;

    private record Scope(Client client, UUID adAccountId, List<UUID> accountIds) {
    }

    private record Window(LocalDate from, LocalDate to) {
    }

    @Override
    @Transactional(readOnly = true)
    public MetricsSummaryResponse summary(UUID agencyId, UUID clientId, UUID adAccountId,
                                          LocalDate from, LocalDate to) {
        Scope scope = resolveScope(agencyId, clientId, adAccountId);
        Window window = resolveWindow(scope.client(), from, to);

        MetricValues totals = scope.accountIds().isEmpty()
                ? MetricValues.empty()
                : toValues(snapshotRepository.totals(agencyId, scope.accountIds(), window.from(), window.to()));

        return new MetricsSummaryResponse(scope.client().getId(), scope.adAccountId(),
                window.from(), window.to(), currencyOf(scope), totals);
    }

    @Override
    @Transactional(readOnly = true)
    public DailySeriesResponse daily(UUID agencyId, UUID clientId, UUID adAccountId, LocalDate from, LocalDate to) {
        Scope scope = resolveScope(agencyId, clientId, adAccountId);
        Window window = resolveWindow(scope.client(), from, to);

        Map<LocalDate, DailyTotals> byDay = new HashMap<>();
        if (!scope.accountIds().isEmpty()) {
            for (DailyTotals row : snapshotRepository.dailyTotals(
                    agencyId, scope.accountIds(), window.from(), window.to())) {
                byDay.put(row.getDay(), row);
            }
        }

        List<DailySeriesResponse.Day> days = new ArrayList<>();
        for (LocalDate day = window.from(); !day.isAfter(window.to()); day = day.plusDays(1)) {
            DailyTotals row = byDay.get(day);
            days.add(row == null
                    ? new DailySeriesResponse.Day(day, false, MetricValues.empty())
                    : new DailySeriesResponse.Day(day, true, toValues(row)));
        }

        return new DailySeriesResponse(scope.client().getId(), scope.adAccountId(),
                window.from(), window.to(), currencyOf(scope), days);
    }

    @Override
    @Transactional(readOnly = true)
    public PageResponse<CampaignMetricsResponse> campaigns(UUID agencyId, UUID clientId, UUID adAccountId,
                                                           LocalDate from, LocalDate to, Pageable pageable) {
        Scope scope = resolveScope(agencyId, clientId, adAccountId);
        Window window = resolveWindow(scope.client(), from, to);

        // The database returns one row per campaign; sorting and paging happen here (see the step notes).
        List<CampaignMetricsResponse> all = new ArrayList<>();
        if (!scope.accountIds().isEmpty()) {
            for (CampaignTotals row : snapshotRepository.campaignTotals(
                    agencyId, scope.accountIds(), window.from(), window.to())) {
                all.add(new CampaignMetricsResponse(row.getAdAccountId(), row.getCampaignId(), row.getCampaignName(),
                        MetricValues.of(row.getSpend(), row.getImpressions(), row.getClicks(),
                                row.getConversions(), row.getConversionValue())));
            }
        }

        Sort.Order order = pageable.getSort().stream().findFirst().orElse(Sort.Order.desc("spend"));
        all.sort(comparatorFor(order.getProperty(), order.isAscending())
                .thenComparing(CampaignMetricsResponse::campaignId)
                .thenComparing(CampaignMetricsResponse::adAccountId));

        int start = (int) Math.min(pageable.getOffset(), all.size());
        int end = Math.min(start + pageable.getPageSize(), all.size());
        return PageResponse.from(new PageImpl<>(all.subList(start, end), pageable, all.size()));
    }

    private Scope resolveScope(UUID agencyId, UUID clientId, UUID adAccountId) {
        if ((clientId == null) == (adAccountId == null)) {
            throw new InvalidFieldException("clientId", "Provide exactly one of clientId or adAccountId");
        }
        if (adAccountId != null) {
            AdAccount account = accountRepository.findByIdAndAgencyId(adAccountId, agencyId)
                    .orElseThrow(() -> new ResourceNotFoundException("Ad account", adAccountId));
            Client client = clientRepository.findByIdAndAgencyId(account.getClientId(), agencyId)
                    .orElseThrow(() -> new ResourceNotFoundException("Client", account.getClientId()));
            return new Scope(client, adAccountId, List.of(adAccountId));
        }
        Client client = clientRepository.findByIdAndAgencyId(clientId, agencyId)
                .orElseThrow(() -> new ResourceNotFoundException("Client", clientId));
        return new Scope(client, null, accountRepository.findIdsByAgencyIdAndClientId(agencyId, clientId));
    }

    private Window resolveWindow(Client client, LocalDate from, LocalDate to) {
        LocalDate today = LocalDate.now(clock.withZone(client.getTimezone()));
        LocalDate end = to != null ? to : today;
        LocalDate start = from != null ? from : end.minusDays(DEFAULT_RANGE_DAYS - 1L);
        if (start.isAfter(end)) {
            throw new InvalidFieldException("from", "Must not be after 'to'");
        }
        if (ChronoUnit.DAYS.between(start, end) + 1 > MAX_RANGE_DAYS) {
            throw new InvalidFieldException("to", "The period cannot exceed " + MAX_RANGE_DAYS + " days");
        }
        return new Window(start, end);
    }

    private static String currencyOf(Scope scope) {
        return scope.client().getCurrency().getCurrencyCode();
    }

    private static MetricValues toValues(Totals totals) {
        if (totals == null || totals.getSpend() == null) {
            return MetricValues.empty();
        }
        return MetricValues.of(totals.getSpend(), totals.getImpressions(), totals.getClicks(),
                totals.getConversions(), totals.getConversionValue());
    }

    private static Comparator<CampaignMetricsResponse> comparatorFor(String property, boolean ascending) {
        return switch (property) {
            case "campaignName" -> by(CampaignMetricsResponse::campaignName, ascending);
            case "spend" -> by(r -> r.metrics().spend(), ascending);
            case "impressions" -> by(r -> r.metrics().impressions(), ascending);
            case "clicks" -> by(r -> r.metrics().clicks(), ascending);
            case "conversions" -> by(r -> r.metrics().conversions(), ascending);
            case "conversionValue" -> by(r -> r.metrics().conversionValue(), ascending);
            case "ctr" -> by(r -> r.metrics().ctr(), ascending);
            case "cpc" -> by(r -> r.metrics().cpc(), ascending);
            case "cpa" -> by(r -> r.metrics().cpa(), ascending);
            case "roas" -> by(r -> r.metrics().roas(), ascending);
            default -> throw new InvalidFieldException("sort",
                    "Cannot sort by '%s'. Use one of: %s".formatted(property, SORTABLE));
        };
    }

    // Nulls (e.g. a CPA with no conversions) always go last, in either direction.
    private static <T extends Comparable<? super T>> Comparator<CampaignMetricsResponse> by(
            Function<CampaignMetricsResponse, T> key, boolean ascending) {
        Comparator<T> order = ascending ? Comparator.naturalOrder() : Comparator.reverseOrder();
        return Comparator.comparing(key, Comparator.nullsLast(order));
    }
}