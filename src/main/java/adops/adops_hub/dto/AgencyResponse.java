package adops.adops_hub.dto;

import io.swagger.v3.oas.annotations.media.Schema;

import java.time.Instant;
import java.util.UUID;

@Schema(description = "An agency registered in AdOps Hub")
public record AgencyResponse(

        @Schema(description = "Agency identifier", example = "cfbf7095-6ec9-40da-9fac-8570b746de4d")
        UUID id,

        @Schema(description = "Agency trade name", example = "Orbita Digital Marketing")
        String name,

        @Schema(description = "Public URL of the agency logo", example = "https://cdn.orbita.example/logo.png")
        String logoUrl,

        @Schema(description = "Primary brand color in hex format", example = "#1A73E8")
        String primaryColor,

        @Schema(description = "Secondary brand color in hex format", example = "#FBBC04")
        String secondaryColor,

        @Schema(description = "Creation moment in UTC", example = "2026-11-26T21:02:14Z")
        Instant createdAt,

        @Schema(description = "Last update moment in UTC", example = "2026-11-26T21:02:14Z")
        Instant updatedAt
) {
}