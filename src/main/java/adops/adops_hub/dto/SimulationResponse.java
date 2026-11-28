package adops.adops_hub.dto;

import io.swagger.v3.oas.annotations.media.Schema;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

@Schema(description = "What a rule would have done over a past period. Nothing was changed in the ad accounts.")
public record SimulationResponse(

        @Schema(example = "c60f452b-44c3-48c5-8333-ece5eb0c7fe1")
        UUID ruleId,

        @Schema(description = "First day evaluated", example = "2026-11-15")
        LocalDate from,

        @Schema(description = "Last day evaluated (today, in the client's timezone)", example = "2026-11-28")
        LocalDate to,

        @Schema(description = "The rule's window, in days", example = "3")
        int windowDays,

        @Schema(description = "Campaign-days that had data and were evaluated", example = "40")
        int evaluatedCampaignDays,

        @Schema(description = "How many times the rule would have fired (the real total, even if the list is cut)",
                example = "6")
        int firingCount,

        @Schema(description = "Distinct campaigns that would have fired", example = "2")
        int campaignsAffected,

        @Schema(description = "True when the list below was cut at 500 entries")
        boolean truncated,

        @Schema(description = "Firings in date order")
        List<Firing> firings,

        @Schema(description = "When this simulation was recorded. It unlocks taking the rule live")
        Instant simulatedAt
) {

    @Schema(description = "One campaign on one day where the condition was met")
    public record Firing(
            UUID adAccountId,
            @Schema(example = "cmp-001") String campaignId,
            @Schema(example = "Prospecção - Topo de funil") String campaignName,
            @Schema(example = "2026-11-26") LocalDate day,
            @Schema(description = "The measured value of the rule's metric over the window", example = "41.20")
            BigDecimal value
    ) {
    }
}