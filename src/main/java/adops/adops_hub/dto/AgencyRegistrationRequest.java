package adops.adops_hub.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;

@Schema(description = "Data required to register an agency together with its first administrator")
public record AgencyRegistrationRequest(

        @Schema(description = "The agency to create", requiredMode = Schema.RequiredMode.REQUIRED)
        @NotNull
        @Valid
        AgencyRequest agency,

        @Schema(description = "The first administrator of the agency", requiredMode = Schema.RequiredMode.REQUIRED)
        @NotNull
        @Valid
        AdminRequest admin
) {
}