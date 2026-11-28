package adops.adops_hub.service.impl;

import adops.adops_hub.enums.ComparisonOperator;
import adops.adops_hub.enums.RuleMetric;
import adops.adops_hub.service.impl.RuleEvaluator.CampaignDay;
import adops.adops_hub.service.impl.RuleEvaluator.Evaluation;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;

class RuleEvaluatorTest {

    private static final UUID ACCOUNT = UUID.fromString("00000000-0000-0000-0000-000000000001");
    private static final LocalDate D1 = LocalDate.of(2026, 11, 1);
    private static final LocalDate D2 = D1.plusDays(1);
    private static final LocalDate D3 = D1.plusDays(2);

    private static CampaignDay row(String campaign, LocalDate day, String spend, long impressions, long clicks,
                                   String conversions, String conversionValue) {
        return new CampaignDay(ACCOUNT, campaign, "Campanha " + campaign, day, new BigDecimal(spend),
                impressions, clicks, new BigDecimal(conversions), new BigDecimal(conversionValue));
    }

    private static CampaignDay spendOnly(String campaign, LocalDate day, String spend) {
        return row(campaign, day, spend, 1000, 50, "1", "0");
    }

    @Test
    void aOneDayWindowJudgesEachDayAlone() {
        List<CampaignDay> rows = List.of(
                spendOnly("A", D1, "90"), spendOnly("A", D2, "150"), spendOnly("A", D3, "100"));

        Evaluation result = RuleEvaluator.evaluate(RuleMetric.SPEND, ComparisonOperator.GREATER_THAN,
                new BigDecimal("100"), 1, rows, D1, D3);

        assertThat(result.evaluatedCampaignDays()).isEqualTo(3);
        assertThat(result.firings()).hasSize(1);
        assertThat(result.firings().get(0).day()).isEqualTo(D2);
        assertThat(result.firings().get(0).value()).isEqualByComparingTo("150");
    }

    @Test
    void theWindowIsTheRatioOfTotalsNotTheAverageOfDailyRatios() {
        // Day 1: CPA 10. Day 2: CPA 100. Over both days: 200 / 11 = 18.18, below 30.
        List<CampaignDay> rows = List.of(
                row("A", D1, "100", 1000, 50, "10", "0"),
                row("A", D2, "100", 1000, 50, "1", "0"));

        Evaluation twoDays = RuleEvaluator.evaluate(RuleMetric.CPA, ComparisonOperator.GREATER_THAN,
                new BigDecimal("30"), 2, rows, D1, D2);
        assertThat(twoDays.firings()).isEmpty();
        assertThat(twoDays.evaluatedCampaignDays()).isEqualTo(2);

        Evaluation oneDay = RuleEvaluator.evaluate(RuleMetric.CPA, ComparisonOperator.GREATER_THAN,
                new BigDecimal("30"), 1, rows, D1, D2);
        assertThat(oneDay.firings()).hasSize(1);
        assertThat(oneDay.firings().get(0).value()).isEqualByComparingTo("100");
    }

    @Test
    void anUndefinedIndicatorNeverFires() {
        // Spent 500 and converted nothing: the CPA does not exist, so a CPA rule stays silent.
        List<CampaignDay> rows = List.of(row("A", D1, "500", 1000, 50, "0", "0"));

        Evaluation result = RuleEvaluator.evaluate(RuleMetric.CPA, ComparisonOperator.GREATER_THAN,
                BigDecimal.ONE, 1, rows, D1, D1);

        assertThat(result.evaluatedCampaignDays()).isEqualTo(1);
        assertThat(result.firings()).isEmpty();
    }

    @Test
    void campaignsAreEvaluatedIndependently() {
        List<CampaignDay> rows = List.of(spendOnly("A", D1, "200"), spendOnly("B", D1, "50"));

        Evaluation result = RuleEvaluator.evaluate(RuleMetric.SPEND, ComparisonOperator.GREATER_THAN,
                new BigDecimal("100"), 1, rows, D1, D1);

        assertThat(result.evaluatedCampaignDays()).isEqualTo(2);
        assertThat(result.firings()).extracting(RuleEvaluator.Firing::campaignId).containsExactly("A");
    }

    @Test
    void aDayWithoutDataIsNotEvaluated() {
        List<CampaignDay> rows = List.of(spendOnly("A", D1, "200"), spendOnly("A", D3, "200"));

        Evaluation result = RuleEvaluator.evaluate(RuleMetric.SPEND, ComparisonOperator.GREATER_THAN,
                new BigDecimal("100"), 1, rows, D1, D3);

        assertThat(result.evaluatedCampaignDays()).isEqualTo(2);
        assertThat(result.firings()).extracting(RuleEvaluator.Firing::day).containsExactly(D1, D3);
    }

    @Test
    void daysBeforeThePeriodFeedTheWindowButAreNotEvaluated() {
        List<CampaignDay> rows = List.of(
                spendOnly("A", D1, "100"), spendOnly("A", D2, "100"), spendOnly("A", D3, "100"));

        // Only D3 is evaluated, but its 3-day window reaches back to D1: 300 > 250.
        Evaluation result = RuleEvaluator.evaluate(RuleMetric.SPEND, ComparisonOperator.GREATER_THAN,
                new BigDecimal("250"), 3, rows, D3, D3);

        assertThat(result.evaluatedCampaignDays()).isEqualTo(1);
        assertThat(result.firings()).hasSize(1);
        assertThat(result.firings().get(0).value()).isEqualByComparingTo("300");
    }

    @Test
    void everyMetricIsReadFromTheWindowTotals() {
        List<CampaignDay> rows = List.of(row("A", D1, "100", 1000, 50, "4", "300"));

        Map<RuleMetric, BigDecimal> values = new EnumMap<>(RuleMetric.class);
        for (RuleMetric metric : RuleMetric.values()) {
            Evaluation result = RuleEvaluator.evaluate(metric, ComparisonOperator.GREATER_THAN_OR_EQUAL,
                    BigDecimal.ZERO, 1, rows, D1, D1);
            assertThat(result.firings()).as(metric.name()).hasSize(1);
            values.put(metric, result.firings().get(0).value());
        }

        assertThat(values.get(RuleMetric.SPEND)).isEqualByComparingTo("100");
        assertThat(values.get(RuleMetric.IMPRESSIONS)).isEqualByComparingTo("1000");
        assertThat(values.get(RuleMetric.CLICKS)).isEqualByComparingTo("50");
        assertThat(values.get(RuleMetric.CONVERSIONS)).isEqualByComparingTo("4");
        assertThat(values.get(RuleMetric.CTR)).isEqualByComparingTo("0.05");
        assertThat(values.get(RuleMetric.CPC)).isEqualByComparingTo("2");
        assertThat(values.get(RuleMetric.CPA)).isEqualByComparingTo("25");
        assertThat(values.get(RuleMetric.ROAS)).isEqualByComparingTo("3");
    }
}