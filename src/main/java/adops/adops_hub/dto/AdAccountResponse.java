package adops.adops_hub.dto;

import adops.adops_hub.enums.ConnectionStatus;
import adops.adops_hub.enums.Platform;
import io.swagger.v3.oas.annotations.media.Schema;

import java.time.Instant;
import java.util.UUID;

@Schema(description = "An ad account connected to a client")
public record AdAccountResponse(

        @Schema(description = "Ad account identifier", example = "c96710df-6e94-4c6c-9421-ed75102bcfd0")
        UUID id,

        @Schema(description = "Client that owns the account", example = "5380b933-a0ca-4eeb-bc7b-15f56d704508")
        UUID clientId,

        @Schema(description = "Ad platform", example = "META")
        Platform platform,

        @Schema(description = "Account id on the platform", example = "act_123456789")
        String externalAccountId,

        @Schema(description = "Account name as reported by the platform", example = "Casa do Café - Principal")
        String displayName,

        @Schema(description = "Whether the hub can currently reach the account", example = "CONNECTED")
        ConnectionStatus connectionStatus,

        @Schema(description = "Last successful metrics sync; null until the first sync", example = "2026-11-28T14:00:00Z")
        Instant lastSyncedAt,

        Instant createdAt,

        Instant updatedAt
) {
}