package adops.adops_hub.enums;

import java.math.BigDecimal;

public enum ComparisonOperator {
    GREATER_THAN,
    GREATER_THAN_OR_EQUAL,
    LESS_THAN,
    LESS_THAN_OR_EQUAL;

    /** A missing value (an undefined indicator, e.g. CPA without conversions) never satisfies a rule. */
    public boolean test(BigDecimal actual, BigDecimal threshold) {
        if (actual == null) {
            return false;
        }
        int comparison = actual.compareTo(threshold);
        return switch (this) {
            case GREATER_THAN -> comparison > 0;
            case GREATER_THAN_OR_EQUAL -> comparison >= 0;
            case LESS_THAN -> comparison < 0;
            case LESS_THAN_OR_EQUAL -> comparison <= 0;
        };
    }
}