package adops.adops_hub.dto;

import adops.adops_hub.enums.ComparisonOperator;
import adops.adops_hub.enums.RuleAction;
import adops.adops_hub.enums.RuleMetric;
import adops.adops_hub.enums.RuleMode;
import io.swagger.v3.oas.annotations.media.Schema;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

@Schema(description = "An automation rule")
public record RuleResponse(

        @Schema(example = "0b9e6c1e-6a40-4d3f-bc3a-5d8a4a5b9f10")
        UUID id,

        @Schema(example = "5380b933-a0ca-4eeb-bc7b-15f56d704508")
        UUID clientId,

        @Schema(example = "CPA alto - pausar")
        String name,

        @Schema(example = "CPA")
        RuleMetric metric,

        @Schema(example = "GREATER_THAN")
        ComparisonOperator operator,

        @Schema(example = "30.0000")
        BigDecimal threshold,

        @Schema(description = "Days the metric is computed over, today included", example = "3")
        int windowDays,

        @Schema(example = "PAUSE_CAMPAIGN")
        RuleAction action,

        @Schema(description = "Only for budget actions", example = "20.00")
        BigDecimal actionPercent,

        @Schema(description = "How the rule runs now. New and edited rules are always DRY_RUN", example = "DRY_RUN")
        RuleMode mode,

        @Schema(description = "A disabled rule is never evaluated", example = "true")
        boolean enabled,

        @Schema(description = "When the current definition was last simulated; null if never (or if edited since)")
        Instant lastSimulatedAt,

        Instant createdAt,

        Instant updatedAt
) {
}