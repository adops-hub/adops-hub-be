package adops.adops_hub.integration;

import java.math.BigDecimal;
import java.time.LocalDate;

/** One campaign on one day, as reported by a platform (in the account's currency). */
public record DailyCampaignMetrics(
        String campaignId,
        String campaignName,
        LocalDate date,
        BigDecimal spend,
        long impressions,
        long clicks,
        BigDecimal conversions,
        BigDecimal conversionValue
) {
}
