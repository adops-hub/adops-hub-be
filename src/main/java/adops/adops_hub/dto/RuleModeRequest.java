package adops.adops_hub.dto;

import adops.adops_hub.enums.RuleMode;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;

@Schema(description = "Changes how a rule runs")
public record RuleModeRequest(

        @Schema(description = "DRY_RUN, ALERT_ONLY or REQUIRES_APPROVAL. Leaving DRY_RUN requires a recorded simulation",
                example = "ALERT_ONLY", requiredMode = Schema.RequiredMode.REQUIRED)
        @NotNull
        RuleMode mode
) {
}