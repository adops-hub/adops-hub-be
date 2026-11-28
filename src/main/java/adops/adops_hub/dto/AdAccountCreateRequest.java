package adops.adops_hub.dto;

import adops.adops_hub.enums.Platform;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.util.UUID;

@Schema(description = "Connects an ad account of a client")
public record AdAccountCreateRequest(

        @Schema(description = "Client that owns the ad account", example = "5380b933-a0ca-4eeb-bc7b-15f56d704508",
                requiredMode = Schema.RequiredMode.REQUIRED)
        @NotNull
        UUID clientId,

        @Schema(description = "Ad platform", example = "META", requiredMode = Schema.RequiredMode.REQUIRED)
        @NotNull
        Platform platform,

        @Schema(description = "Account id on the platform. META: act_ plus digits. GOOGLE: xxx-xxx-xxxx",
                example = "act_123456789", requiredMode = Schema.RequiredMode.REQUIRED)
        @NotBlank
        @Size(max = 64)
        String externalAccountId
) {

    public AdAccountCreateRequest {
        externalAccountId = externalAccountId == null ? null : externalAccountId.strip();
    }
}