package adops.adops_hub.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

@Schema(description = "A refresh token previously issued by login or refresh")
public record RefreshTokenRequest(

        @Schema(description = "Opaque refresh token", example = "q8Zk3u0n5V2xYb7R1tLw9aCdEfGhIjKlMnOpQrStUvW",
                requiredMode = Schema.RequiredMode.REQUIRED, accessMode = Schema.AccessMode.WRITE_ONLY)
        @NotBlank
        @Size(max = 200)
        String refreshToken
) {

    @Override
    public String toString() {
        return "RefreshTokenRequest[refreshToken=***]";
    }
}