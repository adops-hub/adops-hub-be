package adops.adops_hub.dto;

import org.junit.jupiter.api.Test;

import java.math.BigDecimal;

import static org.assertj.core.api.Assertions.assertThat;

class MetricValuesTest {

    @Test
    void computesTheDerivedIndicatorsFromTheTotals() {
        // Real sample from the fake data: Prospecção on 2026-11-28
        MetricValues values = MetricValues.of(
                new BigDecimal("269.38"), 5779, 157, new BigDecimal("3.00"), new BigDecimal("282.00"));

        assertThat(values.ctr()).isEqualByComparingTo("0.0272");
        assertThat(values.cpc()).isEqualByComparingTo("1.72");
        assertThat(values.cpa()).isEqualByComparingTo("89.79");
        assertThat(values.roas()).isEqualByComparingTo("1.05");
    }

    @Test
    void ratiosAreNullWhenTheirDenominatorIsZero() {
        MetricValues values = MetricValues.empty();

        assertThat(values.ctr()).isNull();
        assertThat(values.cpc()).isNull();
        assertThat(values.cpa()).isNull();
        assertThat(values.roas()).isNull();
    }

    @Test
    void zeroSpendHasNoRoasButStillHasCostIndicators() {
        MetricValues values = MetricValues.of(
                new BigDecimal("0.00"), 100, 5, new BigDecimal("1.00"), new BigDecimal("50.00"));

        assertThat(values.roas()).isNull();
        assertThat(values.cpc()).isEqualByComparingTo("0.00");
        assertThat(values.cpa()).isEqualByComparingTo("0.00");
    }

    @Test
    void ratioOfTheTotalsIsNotTheAverageOfTheDailyRatios() {
        // Day 1: 1 click in 10 impressions (10%). Day 2: 9 clicks in 990 impressions (0.91%).
        // The average of the two ratios would be about 5.45%; the real rate is 10 / 1000.
        BigDecimal zero = new BigDecimal("0.00");
        MetricValues total = MetricValues.of(zero, 1000, 10, zero, zero);

        assertThat(total.ctr()).isEqualByComparingTo("0.0100");
    }

    @Test
    void emptyIsAllZeros() {
        MetricValues values = MetricValues.empty();

        assertThat(values.spend()).isEqualByComparingTo("0");
        assertThat(values.impressions()).isZero();
        assertThat(values.clicks()).isZero();
    }
}