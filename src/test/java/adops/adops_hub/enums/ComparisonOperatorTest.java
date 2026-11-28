package adops.adops_hub.enums;

import org.junit.jupiter.api.Test;

import java.math.BigDecimal;

import static org.assertj.core.api.Assertions.assertThat;

class ComparisonOperatorTest {

    private static final BigDecimal THRESHOLD = new BigDecimal("30.00");

    @Test
    void greaterThanIsStrict() {
        assertThat(ComparisonOperator.GREATER_THAN.test(new BigDecimal("30.01"), THRESHOLD)).isTrue();
        assertThat(ComparisonOperator.GREATER_THAN.test(new BigDecimal("30.00"), THRESHOLD)).isFalse();
    }

    @Test
    void greaterThanOrEqualIncludesTheBoundaryEvenWithDifferentScales() {
        assertThat(ComparisonOperator.GREATER_THAN_OR_EQUAL.test(new BigDecimal("30.0"), THRESHOLD)).isTrue();
        assertThat(ComparisonOperator.GREATER_THAN_OR_EQUAL.test(new BigDecimal("29.99"), THRESHOLD)).isFalse();
    }

    @Test
    void lessThanIsStrict() {
        assertThat(ComparisonOperator.LESS_THAN.test(new BigDecimal("29.99"), THRESHOLD)).isTrue();
        assertThat(ComparisonOperator.LESS_THAN.test(new BigDecimal("30"), THRESHOLD)).isFalse();
    }

    @Test
    void lessThanOrEqualIncludesTheBoundary() {
        assertThat(ComparisonOperator.LESS_THAN_OR_EQUAL.test(new BigDecimal("30.000"), THRESHOLD)).isTrue();
        assertThat(ComparisonOperator.LESS_THAN_OR_EQUAL.test(new BigDecimal("30.01"), THRESHOLD)).isFalse();
    }

    @Test
    void anUndefinedValueNeverSatisfiesAnyOperator() {
        for (ComparisonOperator operator : ComparisonOperator.values()) {
            assertThat(operator.test(null, THRESHOLD)).isFalse();
        }
    }
}