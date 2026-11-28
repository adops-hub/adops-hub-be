package adops.adops_hub.dto;

import io.swagger.v3.oas.annotations.media.Schema;

import java.time.LocalDate;
import java.util.UUID;

@Schema(description = "Totals for a period, for one client or one ad account")
public record MetricsSummaryResponse(

        @Schema(description = "Client the numbers belong to", example = "5380b933-a0ca-4eeb-bc7b-15f56d704508")
        UUID clientId,

        @Schema(description = "Set when the query was for a single ad account; null for a whole client")
        UUID adAccountId,

        @Schema(description = "First day of the period (client time zone)", example = "2026-11-22")
        LocalDate from,

        @Schema(description = "Last day of the period (client time zone)", example = "2026-11-28")
        LocalDate to,

        @Schema(description = "Currency of every money value (the client's currency)", example = "BRL")
        String currency,

        MetricValues totals
) {
}