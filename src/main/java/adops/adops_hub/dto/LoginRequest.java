package adops.adops_hub.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

import java.util.Locale;

@Schema(description = "Credentials to sign in")
public record LoginRequest(

        @Schema(description = "Login e-mail, case-insensitive", example = "ana.souza@orbita.example",
                requiredMode = Schema.RequiredMode.REQUIRED)
        @NotBlank
        @Size(max = 254)
        String email,

        @Schema(description = "Account password", example = "senha-forte-123",
                requiredMode = Schema.RequiredMode.REQUIRED, accessMode = Schema.AccessMode.WRITE_ONLY)
        @NotBlank
        @Size(max = 128)
        String password
) {

    public LoginRequest {
        email = email == null ? null : email.strip().toLowerCase(Locale.ROOT);
    }

    @Override
    public String toString() {
        return "LoginRequest[email=%s]".formatted(email);
    }
}