package adops.adops_hub.dto;

import io.swagger.v3.oas.annotations.media.Schema;

@Schema(description = "Access token issued after a successful sign-in")
public record TokenResponse(

        @Schema(description = "Signed JWT. Send it in the Authorization header as: Bearer <token>",
                example = "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9.eyJzdWIiOiI1ZTBmN2MxYSJ9.c2lnbmF0dXJl")
        String accessToken,

        @Schema(description = "Token type, always Bearer", example = "Bearer")
        String tokenType,

        @Schema(description = "Seconds until the access token expires", example = "900")
        long expiresIn
) {
}