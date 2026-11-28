package adops.adops_hub.dto;

import io.swagger.v3.oas.annotations.media.Schema;

import java.time.Instant;
import java.time.LocalDate;
import java.util.UUID;

@Schema(description = "Result of a metrics sync")
public record SyncResponse(

        @Schema(description = "Ad account that was synced", example = "76eb2d66-653d-4562-ac6a-1256372eba48")
        UUID adAccountId,

        @Schema(description = "First day of the synced window (client time zone)", example = "2026-11-22")
        LocalDate from,

        @Schema(description = "Last day of the synced window (client time zone)", example = "2026-11-28")
        LocalDate to,

        @Schema(description = "Campaign-days stored for the first time", example = "21")
        int created,

        @Schema(description = "Campaign-days that already existed and were refreshed", example = "0")
        int updated,

        @Schema(description = "When the sync finished", example = "2026-11-28T14:30:00Z")
        Instant syncedAt
) {
}