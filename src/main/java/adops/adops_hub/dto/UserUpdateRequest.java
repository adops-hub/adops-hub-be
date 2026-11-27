package adops.adops_hub.dto;

import adops.adops_hub.enums.Role;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

@Schema(description = "Data required to replace a user's profile. The e-mail and the password cannot be changed here.")
public record UserUpdateRequest(

        @Schema(description = "User full name", example = "Ana Souza Lima",
                requiredMode = Schema.RequiredMode.REQUIRED)
        @NotBlank
        @Size(max = 150)
        String name,

        @Schema(description = """
                Access level. ADMIN: manages the agency and its users and approves write actions. \
                MANAGER: operates the clients and approves write actions. VIEWER: read-only.""",
                example = "MANAGER", requiredMode = Schema.RequiredMode.REQUIRED)
        @NotNull
        Role role,

        @Schema(description = "Whether the user can sign in. Inactive users keep their history.",
                example = "true", requiredMode = Schema.RequiredMode.REQUIRED)
        @NotNull
        Boolean active
) {

    public UserUpdateRequest {
        name = name == null ? null : name.strip();
    }
}