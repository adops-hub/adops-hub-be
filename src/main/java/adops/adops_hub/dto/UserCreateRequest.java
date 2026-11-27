package adops.adops_hub.dto;

import adops.adops_hub.enums.Role;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.util.Locale;

@Schema(description = "Data required to create a user")
public record UserCreateRequest(

        @Schema(description = "User full name", example = "Ana Souza",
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
        String password,

        @Schema(description = """
                Access level. ADMIN: manages the agency and its users and approves write actions. \
                MANAGER: operates the clients and approves write actions. VIEWER: read-only.""",
                example = "MANAGER", requiredMode = Schema.RequiredMode.REQUIRED)
        @NotNull
        Role role
) {

    public UserCreateRequest {
        name = name == null ? null : name.strip();
        email = email == null ? null : email.strip().toLowerCase(Locale.ROOT);
    }

    @Override
    public String toString() {
        return "UserCreateRequest[email=%s, role=%s]".formatted(email, role);
    }
}