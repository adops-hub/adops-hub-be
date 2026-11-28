package adops.adops_hub.dto;

import adops.adops_hub.enums.ComparisonOperator;
import adops.adops_hub.enums.RuleAction;
import adops.adops_hub.enums.RuleMetric;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;
import java.util.UUID;

@Schema(description = "Creates a rule. It always starts in DRY_RUN (simulation) mode.")
public record RuleCreateRequest(

        @Schema(description = "Client the rule applies to", example = "5380b933-a0ca-4eeb-bc7b-15f56d704508",
                requiredMode = Schema.RequiredMode.REQUIRED)
        @NotNull
        UUID clientId,

        @Schema(description = "Rule name, unique per client (case-insensitive)", example = "CPA alto - pausar",
                requiredMode = Schema.RequiredMode.REQUIRED)
        @NotBlank
        @Size(max = 150)
        String name,

        @Schema(description = "What is measured. CTR is a fraction (0.02 = 2%)", example = "CPA",
                requiredMode = Schema.RequiredMode.REQUIRED)
        @NotNull
        RuleMetric metric,

        @Schema(description = "Comparison", example = "GREATER_THAN", requiredMode = Schema.RequiredMode.REQUIRED)
        @NotNull
        ComparisonOperator operator,

        @Schema(description = "Limit the metric is compared with", example = "30", requiredMode = Schema.RequiredMode.REQUIRED)
        @NotNull
        @DecimalMin("0")
        @Digits(integer = 10, fraction = 4)
        BigDecimal threshold,

        @Schema(description = "The metric is computed over the last N days, today included (1 to 30)", example = "3",
                requiredMode = Schema.RequiredMode.REQUIRED)
        @NotNull
        @Min(1)
        @Max(30)
        Integer windowDays,

        @Schema(description = "What happens when the condition is met", example = "PAUSE_CAMPAIGN",
                requiredMode = Schema.RequiredMode.REQUIRED)
        @NotNull
        RuleAction action,

        @Schema(description = "Budget change in percent (1 to 50). Required for DECREASE_BUDGET and INCREASE_BUDGET, "
                + "not allowed for the other actions", example = "20")
        @DecimalMin("1")
        @DecimalMax("50")
        @Digits(integer = 2, fraction = 2)
        BigDecimal actionPercent
) {

    public RuleCreateRequest {
        name = name == null ? null : name.strip();
    }
}