package adops.adops_hub.dto;

import io.swagger.v3.oas.annotations.media.Schema;

import java.util.UUID;

@Schema(description = "Totals of one campaign over the period")
public record CampaignMetricsResponse(

        @Schema(description = "Ad account the campaign belongs to", example = "76eb2d66-653d-4562-ac6a-1256372eba48")
        UUID adAccountId,

        @Schema(description = "Campaign id on the platform", example = "cmp-001")
        String campaignId,

        @Schema(description = "Campaign name", example = "Remarketing")
        String campaignName,

        MetricValues metrics
) {
}