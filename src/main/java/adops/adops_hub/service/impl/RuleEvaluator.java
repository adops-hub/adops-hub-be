package adops.adops_hub.service.impl;

import adops.adops_hub.dto.MetricValues;
import adops.adops_hub.enums.ComparisonOperator;
import adops.adops_hub.enums.RuleMetric;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

/**
 * Decides, day by day and campaign by campaign, whether a rule's condition was met. Pure logic: no database,
 * no clock, no Spring. For each evaluated day D the metric is computed over the {@code windowDays} days that end
 * on D (ratios from the totals, exactly like the metrics screens).
 */
public final class RuleEvaluator {

    private RuleEvaluator() {
    }

    /** One campaign's totals for one day. */
    public record CampaignDay(UUID adAccountId, String campaignId, String campaignName, LocalDate day,
                              BigDecimal spend, long impressions, long clicks,
                              BigDecimal conversions, BigDecimal conversionValue) {
    }

    public record Firing(UUID adAccountId, String campaignId, String campaignName, LocalDate day, BigDecimal value) {
    }

    public record Evaluation(int evaluatedCampaignDays, List<Firing> firings) {
    }

    private record CampaignKey(UUID adAccountId, String campaignId) {
    }

    /**
     * @param rows every row from {@code from - (windowDays - 1)} to {@code to}; earlier rows only feed the windows
     * @param from first day to evaluate
     * @param to   last day to evaluate
     */
    public static Evaluation evaluate(RuleMetric metric, ComparisonOperator operator, BigDecimal threshold,
                                      int windowDays, List<CampaignDay> rows, LocalDate from, LocalDate to) {
        Map<CampaignKey, Map<LocalDate, CampaignDay>> byCampaign = new LinkedHashMap<>();
        for (CampaignDay row : rows) {
            byCampaign.computeIfAbsent(new CampaignKey(row.adAccountId(), row.campaignId()), k -> new HashMap<>())
                    .put(row.day(), row);
        }

        int evaluated = 0;
        List<Firing> firings = new ArrayList<>();
        for (Map<LocalDate, CampaignDay> byDay : byCampaign.values()) {
            for (LocalDate day = from; !day.isAfter(to); day = day.plusDays(1)) {
                CampaignDay current = byDay.get(day);
                if (current == null) {
                    continue; // no data that day: the campaign is not evaluated
                }
                evaluated++;
                BigDecimal value = extract(metric, windowValues(byDay, day, windowDays));
                if (operator.test(value, threshold)) {
                    firings.add(new Firing(current.adAccountId(), current.campaignId(), current.campaignName(),
                            day, value));
                }
            }
        }

        firings.sort(Comparator.comparing(Firing::day)
                .thenComparing(Firing::campaignName)
                .thenComparing(Firing::campaignId)
                .thenComparing(Firing::adAccountId));
        return new Evaluation(evaluated, firings);
    }

    private static MetricValues windowValues(Map<LocalDate, CampaignDay> byDay, LocalDate end, int windowDays) {
        BigDecimal spend = BigDecimal.ZERO;
        BigDecimal conversions = BigDecimal.ZERO;
        BigDecimal conversionValue = BigDecimal.ZERO;
        long impressions = 0;
        long clicks = 0;
        for (int i = 0; i < windowDays; i++) {
            CampaignDay row = byDay.get(end.minusDays(i));
            if (row == null) {
                continue;
            }
            spend = spend.add(row.spend());
            impressions += row.impressions();
            clicks += row.clicks();
            conversions = conversions.add(row.conversions());
            conversionValue = conversionValue.add(row.conversionValue());
        }
        return MetricValues.of(spend, impressions, clicks, conversions, conversionValue);
    }

    /** The value a rule compares: null for an undefined indicator (e.g. CPA without conversions). */
    private static BigDecimal extract(RuleMetric metric, MetricValues values) {
        return switch (metric) {
            case SPEND -> values.spend();
            case IMPRESSIONS -> BigDecimal.valueOf(values.impressions());
            case CLICKS -> BigDecimal.valueOf(values.clicks());
            case CONVERSIONS -> values.conversions();
            case CTR -> values.ctr();
            case CPC -> values.cpc();
            case CPA -> values.cpa();
            case ROAS -> values.roas();
        };
    }
}