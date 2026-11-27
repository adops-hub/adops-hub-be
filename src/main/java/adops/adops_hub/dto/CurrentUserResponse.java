package adops.adops_hub.dto;

import adops.adops_hub.config.JwtClaims;
import adops.adops_hub.enums.Role;
import io.swagger.v3.oas.annotations.media.Schema;
import org.springframework.security.oauth2.jwt.Jwt;

import java.util.UUID;

@Schema(description = "The identity carried by the access token")
public record CurrentUserResponse(

        @Schema(description = "User identifier", example = "5e0f7c1a-3b2d-4c98-8f6e-1a2b3c4d5e6f")
        UUID userId,

        @Schema(description = "Agency the user belongs to", example = "cfbf7095-6ec9-40da-9fac-8570b746de4d")
        UUID agencyId,

        @Schema(description = "Access level: ADMIN, MANAGER or VIEWER", example = "ADMIN")
        Role role
) {

    public static CurrentUserResponse from(Jwt jwt) {
        return new CurrentUserResponse(
                UUID.fromString(jwt.getSubject()),
                UUID.fromString(jwt.getClaimAsString(JwtClaims.AGENCY_ID)),
                Role.valueOf(jwt.getClaimAsString(JwtClaims.ROLE)));
    }
}