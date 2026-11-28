package adops.adops_hub.service;

import adops.adops_hub.dto.SyncResponse;

import java.util.UUID;

public interface MetricSyncService {

    SyncResponse sync(UUID agencyId, UUID adAccountId, int days);
}