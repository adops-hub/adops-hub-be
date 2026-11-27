package adops.adops_hub.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

import java.util.Locale;

@Schema(description = "The first administrator of a new agency")
public record AdminRequest(

        @Schema(description = "Administrator full name", example = "Ana Souza",
                requiredMode = Schema.RequiredMode.REQUIRED)
        @NotBlank
        @Size(max = 150)
        String name,

        @Schema(description = "Login e-mail, unique across the whole system. Stored in lower case.",
                example = "ana.souza@orbita.example", requiredMode = Schema.RequiredMode.REQUIRED)
        @NotBlank
        @Email
        @Size(max = 254)
        String email,

        @Schema(description = "Initial password, 10 to 72 characters. It is never returned by the API.",
                example = "senha-forte-123", requiredMode = Schema.RequiredMode.REQUIRED,
                accessMode = Schema.AccessMode.WRITE_ONLY)
        @NotBlank
        @Size(min = 10, max = 72)
        String password
) {

    public AdminRequest {
        name = name == null ? null : name.strip();
        email = email == null ? null : email.strip().toLowerCase(Locale.ROOT);
    }

    @Override
    public String toString() {
        return "AdminRequest[email=%s]".formatted(email);
    }
}