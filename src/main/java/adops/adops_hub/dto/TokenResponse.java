package adops.adops_hub.dto;

import io.swagger.v3.oas.annotations.media.Schema;

@Schema(description = "Tokens issued after a successful sign-in or refresh")
public record TokenResponse(

        @Schema(description = "Signed JWT. Send it in the Authorization header as: Bearer <token>",
                example = "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9.eyJzdWIiOiI1ZTBmN2MxYSJ9.c2lnbmF0dXJl")
        String accessToken,

        @Schema(description = "Token type, always Bearer", example = "Bearer")
        String tokenType,

        @Schema(description = "Seconds until the access token expires", example = "900")
        long expiresIn,

        @Schema(description = "Single-use token to obtain a new pair. Keep it private; each use replaces it.",
                example = "q8Zk3u0n5V2xYb7R1tLw9aCdEfGhIjKlMnOpQrStUvW")
        String refreshToken
) {

        @Override
        public String toString() {
                return "TokenResponse[tokenType=%s, expiresIn=%d]".formatted(tokenType, expiresIn);
        }
}