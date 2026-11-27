package adops.adops_hub.dto;

import io.swagger.v3.oas.annotations.media.Schema;

import java.time.Instant;
import java.time.ZoneId;
import java.util.Currency;
import java.util.UUID;

@Schema(description = "A client of an agency")
public record ClientResponse(

        @Schema(description = "Client identifier", example = "8a1f3c52-5d0e-4b7a-9c61-2f4e7d9b0a13")
        UUID id,

        @Schema(description = "Identifier of the agency that owns the client", example = "cfbf7095-6ec9-40da-9fac-8570b746de4d")
        UUID agencyId,

        @Schema(description = "Client trade name", example = "Clinica Sorriso")
        String name,

        @Schema(description = "Currency of the client's ad accounts, ISO 4217 code", example = "BRL", type = "string")
        Currency currency,

        @Schema(description = "Time zone, IANA zone id", example = "America/Sao_Paulo", type = "string")
        ZoneId timezone,

        @Schema(description = "Creation moment in UTC", example = "2026-11-27T14:20:05Z")
        Instant createdAt,

        @Schema(description = "Last update moment in UTC", example = "2026-11-27T14:20:05Z")
        Instant updatedAt
) {
}