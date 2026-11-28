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

@Schema(description = "Replaces the definition of a rule. The rule goes back to DRY_RUN and its simulation is discarded.")
public record RuleUpdateRequest(

        @Schema(example = "CPA alto - pausar", requiredMode = Schema.RequiredMode.REQUIRED)
        @NotBlank
        @Size(max = 150)
        String name,

        @Schema(example = "CPA", requiredMode = Schema.RequiredMode.REQUIRED)
        @NotNull
        RuleMetric metric,

        @Schema(example = "GREATER_THAN", requiredMode = Schema.RequiredMode.REQUIRED)
        @NotNull
        ComparisonOperator operator,

        @Schema(example = "35", requiredMode = Schema.RequiredMode.REQUIRED)
        @NotNull
        @DecimalMin("0")
        @Digits(integer = 10, fraction = 4)
        BigDecimal threshold,

        @Schema(example = "3", requiredMode = Schema.RequiredMode.REQUIRED)
        @NotNull
        @Min(1)
        @Max(30)
        Integer windowDays,

        @Schema(example = "PAUSE_CAMPAIGN", requiredMode = Schema.RequiredMode.REQUIRED)
        @NotNull
        RuleAction action,

        @Schema(description = "Required for budget actions, not allowed otherwise", example = "20")
        @DecimalMin("1")
        @DecimalMax("50")
        @Digits(integer = 2, fraction = 2)
        BigDecimal actionPercent
) {

    public RuleUpdateRequest {
        name = name == null ? null : name.strip();
    }
}