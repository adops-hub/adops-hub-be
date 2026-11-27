package adops.adops_hub.exception;

import io.swagger.v3.oas.annotations.media.Schema;

@Schema(description = "A field that failed validation")
public record FieldViolation(

        @Schema(description = "Name of the invalid field", example = "primaryColor")
        String field,

        @Schema(description = "Why the value was rejected", example = "must be a hex color like #1A73E8")
        String message
) {
}