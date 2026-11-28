package adops.adops_hub.service.impl;

import adops.adops_hub.exception.ResourceNotFoundException;
import adops.adops_hub.integration.DailyCampaignMetrics;
import adops.adops_hub.model.AdAccount;
import adops.adops_hub.model.MetricSnapshot;
import adops.adops_hub.repository.AdAccountRepository;
import adops.adops_hub.repository.MetricSnapshotRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

/**
 * Stores fetched metrics in one transaction. It is a separate bean on purpose: a @Transactional method
 * called from inside the same bean would skip the Spring proxy and run without a transaction.
 */
@Component
@RequiredArgsConstructor
public class MetricSnapshotWriter {

    public record WriteResult(int created, int updated) {
    }

    private record Key(String campaignId, LocalDate date) {
    }

    private final MetricSnapshotRepository snapshotRepository;
    private final AdAccountRepository accountRepository;

    @Transactional
    public WriteResult store(UUID agencyId, UUID adAccountId, List<DailyCampaignMetrics> fetched,
                             LocalDate from, LocalDate to, Instant syncedAt) {
        Map<Key, MetricSnapshot> existing = new HashMap<>();
        for (MetricSnapshot snapshot : snapshotRepository
                .findAllByAdAccountIdAndAgencyIdAndMetricDateBetween(adAccountId, agencyId, from, to)) {
            existing.put(new Key(snapshot.getCampaignExternalId(), snapshot.getMetricDate()), snapshot);
        }

        // If the platform repeats a campaign on the same day, the last row wins.
        Map<Key, DailyCampaignMetrics> incoming = new LinkedHashMap<>();
        for (DailyCampaignMetrics metrics : fetched) {
            incoming.put(new Key(metrics.campaignId(), metrics.date()), metrics);
        }

        int created = 0;
        int updated = 0;
        List<MetricSnapshot> toSave = new ArrayList<>();
        for (Map.Entry<Key, DailyCampaignMetrics> entry : incoming.entrySet()) {
            DailyCampaignMetrics metrics = entry.getValue();
            MetricSnapshot snapshot = existing.get(entry.getKey());
            if (snapshot == null) {
                snapshot = new MetricSnapshot();
                snapshot.setAgencyId(agencyId);
                snapshot.setAdAccountId(adAccountId);
                snapshot.setCampaignExternalId(metrics.campaignId());
                snapshot.setMetricDate(metrics.date());
                created++;
            } else {
                updated++;
            }
            snapshot.setCampaignName(metrics.campaignName());
            snapshot.setSpend(metrics.spend());
            snapshot.setImpressions(metrics.impressions());
            snapshot.setClicks(metrics.clicks());
            snapshot.setConversions(metrics.conversions());
            snapshot.setConversionValue(metrics.conversionValue());
            toSave.add(snapshot);
        }
        snapshotRepository.saveAll(toSave);

        AdAccount account = accountRepository.findByIdAndAgencyId(adAccountId, agencyId)
                .orElseThrow(() -> new ResourceNotFoundException("Ad account", adAccountId));
        account.setLastSyncedAt(syncedAt);

        return new WriteResult(created, updated);
    }
}