package adops.adops_hub.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

@Schema(description = "Data required to create an agency")
public record AgencyRequest(

        @Schema(description = "Agency trade name", example = "Orbita Digital Marketing",
                requiredMode = Schema.RequiredMode.REQUIRED)
        @NotBlank
        @Size(max = 150)
        String name,

        @Schema(description = "Public URL of the agency logo, used in white-label reports",
                example = "https://cdn.orbita.example/logo.png")
        @Size(max = 500)
        String logoUrl,

        @Schema(description = "Primary brand color in hex format", example = "#1A73E8")
        @Pattern(regexp = "^#[0-9A-Fa-f]{6}$", message = "must be a hex color like #1A73E8")
        String primaryColor,

        @Schema(description = "Secondary brand color in hex format", example = "#FBBC04")
        @Pattern(regexp = "^#[0-9A-Fa-f]{6}$", message = "must be a hex color like #1A73E8")
        String secondaryColor
) {

    public AgencyRequest {
        name = name == null ? null : name.strip();
    }
}