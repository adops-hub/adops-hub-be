package adops.adops_hub.service;

import adops.adops_hub.dto.CampaignMetricsResponse;
import adops.adops_hub.dto.DailySeriesResponse;
import adops.adops_hub.dto.MetricsSummaryResponse;
import adops.adops_hub.dto.PageResponse;
import org.springframework.data.domain.Pageable;

import java.time.LocalDate;
import java.util.UUID;

/**
 * Every query is for exactly one client or exactly one ad account, so all money is in one currency.
 */
public interface MetricQueryService {

    MetricsSummaryResponse summary(UUID agencyId, UUID clientId, UUID adAccountId, LocalDate from, LocalDate to);

    DailySeriesResponse daily(UUID agencyId, UUID clientId, UUID adAccountId, LocalDate from, LocalDate to);

    PageResponse<CampaignMetricsResponse> campaigns(UUID agencyId, UUID clientId, UUID adAccountId,
                                                    LocalDate from, LocalDate to, Pageable pageable);
}