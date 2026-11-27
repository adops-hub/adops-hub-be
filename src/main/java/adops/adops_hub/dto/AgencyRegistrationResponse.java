package adops.adops_hub.dto;

import io.swagger.v3.oas.annotations.media.Schema;

@Schema(description = "A newly registered agency and its first administrator")
public record AgencyRegistrationResponse(

        @Schema(description = "The created agency")
        AgencyResponse agency,

        @Schema(description = "The created administrator")
        UserResponse admin
) {
}