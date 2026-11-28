package adops.adops_hub.service.impl;

import adops.adops_hub.dto.SyncResponse;
import adops.adops_hub.enums.ConnectionStatus;
import adops.adops_hub.exception.ConflictException;
import adops.adops_hub.exception.InvalidFieldException;
import adops.adops_hub.exception.ResourceNotFoundException;
import adops.adops_hub.integration.AdPlatformRegistry;
import adops.adops_hub.integration.DailyCampaignMetrics;
import adops.adops_hub.integration.PlatformException;
import adops.adops_hub.model.AdAccount;
import adops.adops_hub.model.Client;
import adops.adops_hub.repository.AdAccountRepository;
import adops.adops_hub.repository.ClientRepository;
import adops.adops_hub.service.MetricSyncService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.time.Clock;
import java.time.Instant;
import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

@Slf4j
@Service
@RequiredArgsConstructor
public class MetricSyncServiceImpl implements MetricSyncService {

    private static final int MAX_DAYS = 90;

    private final AdAccountRepository accountRepository;
    private final ClientRepository clientRepository;
    private final AdPlatformRegistry registry;
    private final MetricSnapshotWriter writer;
    private final Clock clock;

    // Not @Transactional on purpose: the call to the platform must not hold a database transaction open.
    @Override
    public SyncResponse sync(UUID agencyId, UUID adAccountId, int days) {
        if (days < 1 || days > MAX_DAYS) {
            throw new InvalidFieldException("days", "Must be between 1 and " + MAX_DAYS);
        }

        AdAccount account = accountRepository.findByIdAndAgencyId(adAccountId, agencyId)
                .orElseThrow(() -> new ResourceNotFoundException("Ad account", adAccountId));
        if (!account.getConnectionStatus().canSync()) {
            throw new ConflictException(
                    "The ad account is not connected (status %s). Check the connection first"
                            .formatted(account.getConnectionStatus()));
        }

        Client client = clientRepository.findByIdAndAgencyId(account.getClientId(), agencyId)
                .orElseThrow(() -> new ResourceNotFoundException("Client", account.getClientId()));

        // "Today" is the client's today: platforms report each day in the account's time zone.
        LocalDate to = LocalDate.now(clock.withZone(client.getTimezone()));
        LocalDate from = to.minusDays(days - 1L);

        List<DailyCampaignMetrics> fetched;
        try {
            fetched = registry.forPlatform(account.getPlatform())
                    .fetchDailyMetrics(account.getExternalAccountId(), from, to);
        } catch (PlatformException e) {
            recordFailure(account, e);
            throw e;
        }

        Instant syncedAt = Instant.now(clock);
        MetricSnapshotWriter.WriteResult result = writer.store(agencyId, adAccountId, fetched, from, to, syncedAt);
        log.info("Metrics synced: adAccountId={}, from={}, to={}, created={}, updated={}",
                adAccountId, from, to, result.created(), result.updated());
        return new SyncResponse(adAccountId, from, to, result.created(), result.updated(), syncedAt);
    }

    private void recordFailure(AdAccount account, PlatformException e) {
        ConnectionStatus newStatus = switch (e.getReason()) {
            case ACCOUNT_NOT_FOUND -> ConnectionStatus.ERROR;
            case AUTHORIZATION_EXPIRED -> ConnectionStatus.EXPIRED;
            case UNAVAILABLE -> null; // temporary failure: keep the last known status
        };
        if (newStatus != null) {
            account.setConnectionStatus(newStatus);
            accountRepository.saveAndFlush(account);
        }
    }
}