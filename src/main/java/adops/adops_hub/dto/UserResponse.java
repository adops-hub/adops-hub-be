package adops.adops_hub.dto;

import adops.adops_hub.enums.Role;
import io.swagger.v3.oas.annotations.media.Schema;

import java.time.Instant;
import java.util.UUID;

@Schema(description = "A user of an agency")
public record UserResponse(

        @Schema(description = "User identifier", example = "5e0f7c1a-3b2d-4c98-8f6e-1a2b3c4d5e6f")
        UUID id,

        @Schema(description = "Identifier of the agency the user belongs to", example = "cfbf7095-6ec9-40da-9fac-8570b746de4d")
        UUID agencyId,

        @Schema(description = "User full name", example = "Ana Souza")
        String name,

        @Schema(description = "Login e-mail", example = "ana.souza@orbita.example")
        String email,

        @Schema(description = "Access level: ADMIN (manages the agency and users, approves write actions), "
                + "MANAGER (operates clients, approves write actions) or VIEWER (read-only)", example = "MANAGER")
        Role role,

        @Schema(description = "Whether the user can sign in", example = "true")
        boolean active,

        @Schema(description = "Creation moment in UTC", example = "2026-11-27T17:50:00Z")
        Instant createdAt,

        @Schema(description = "Last update moment in UTC", example = "2026-11-27T17:50:00Z")
        Instant updatedAt
) {
}