package adops.adops_hub.dto;

import io.swagger.v3.oas.annotations.media.Schema;

import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

@Schema(description = "One entry per calendar day of the period, including days with no synced data")
public record DailySeriesResponse(

        @Schema(description = "Client the numbers belong to", example = "5380b933-a0ca-4eeb-bc7b-15f56d704508")
        UUID clientId,

        @Schema(description = "Set when the query was for a single ad account; null for a whole client")
        UUID adAccountId,

        @Schema(example = "2026-11-22")
        LocalDate from,

        @Schema(example = "2026-11-28")
        LocalDate to,

        @Schema(description = "Currency of every money value (the client's currency)", example = "BRL")
        String currency,

        List<Day> days
) {

    @Schema(description = "One calendar day")
    public record Day(

            @Schema(example = "2026-11-28")
            LocalDate date,

            @Schema(description = "False when nothing was synced for this day: unknown, which is not the same as zero")
            boolean hasData,

            MetricValues metrics
    ) {
    }
}