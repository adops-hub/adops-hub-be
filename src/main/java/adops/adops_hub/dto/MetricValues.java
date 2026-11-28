package adops.adops_hub.dto;

import io.swagger.v3.oas.annotations.media.Schema;

import java.math.BigDecimal;
import java.math.RoundingMode;

@Schema(description = "Totals and derived indicators. Ratios are computed from the totals (never averaged) "
        + "and are null when their denominator is zero.")
public record MetricValues(

        @Schema(description = "Amount spent, in the client's currency", example = "3261.52")
        BigDecimal spend,

        @Schema(description = "Times the ads were shown", example = "42310")
        long impressions,

        @Schema(description = "Clicks on the ads", example = "2704")
        long clicks,

        @Schema(description = "Conversions (can be fractional on some platforms)", example = "128.00")
        BigDecimal conversions,

        @Schema(description = "Value of the conversions, in the client's currency", example = "9840.00")
        BigDecimal conversionValue,

        @Schema(description = "Click-through rate as a ratio: clicks / impressions. 0.0272 means 2.72%",
                example = "0.0272")
        BigDecimal ctr,

        @Schema(description = "Cost per click: spend / clicks", example = "1.21")
        BigDecimal cpc,

        @Schema(description = "Cost per conversion: spend / conversions. Null when there were no conversions",
                example = "25.48")
        BigDecimal cpa,

        @Schema(description = "Return on ad spend: conversionValue / spend. 3.02 means 3.02x", example = "3.02")
        BigDecimal roas
) {

    public static MetricValues of(BigDecimal spend, long impressions, long clicks,
                                  BigDecimal conversions, BigDecimal conversionValue) {
        return new MetricValues(
                spend, impressions, clicks, conversions, conversionValue,
                ratio(BigDecimal.valueOf(clicks), BigDecimal.valueOf(impressions), 4),
                ratio(spend, BigDecimal.valueOf(clicks), 2),
                ratio(spend, conversions, 2),
                ratio(conversionValue, spend, 2));
    }

    public static MetricValues empty() {
        BigDecimal zero = BigDecimal.ZERO.setScale(2);
        return of(zero, 0, 0, zero, zero);
    }

    private static BigDecimal ratio(BigDecimal numerator, BigDecimal denominator, int scale) {
        if (denominator.signum() == 0) {
            return null;
        }
        return numerator.divide(denominator, scale, RoundingMode.HALF_UP);
    }
}