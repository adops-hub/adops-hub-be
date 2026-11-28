package adops.adops_hub.repository;

import adops.adops_hub.model.MetricSnapshot;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Collection;
import java.util.List;
import java.util.UUID;

public interface MetricSnapshotRepository extends JpaRepository<MetricSnapshot, UUID> {

    /** Sums over a set of rows. All getters are null when there were no rows. */
    interface Totals {
        BigDecimal getSpend();

        Long getImpressions();

        Long getClicks();

        BigDecimal getConversions();

        BigDecimal getConversionValue();
    }

    interface DailyTotals extends Totals {
        LocalDate getDay();
    }

    interface CampaignTotals extends Totals {
        UUID getAdAccountId();

        String getCampaignId();

        String getCampaignName();
    }

    List<MetricSnapshot> findAllByAdAccountIdAndAgencyIdAndMetricDateBetween(
            UUID adAccountId, UUID agencyId, LocalDate from, LocalDate to);

    @Query("""
            select sum(m.spend) as spend,
                   sum(m.impressions) as impressions,
                   sum(m.clicks) as clicks,
                   sum(m.conversions) as conversions,
                   sum(m.conversionValue) as conversionValue
              from MetricSnapshot m
             where m.agencyId = :agencyId
               and m.adAccountId in :accountIds
               and m.metricDate between :from and :to
            """)
    Totals totals(@Param("agencyId") UUID agencyId, @Param("accountIds") Collection<UUID> accountIds,
                  @Param("from") LocalDate from, @Param("to") LocalDate to);

    @Query("""
            select m.metricDate as day,
                   sum(m.spend) as spend,
                   sum(m.impressions) as impressions,
                   sum(m.clicks) as clicks,
                   sum(m.conversions) as conversions,
                   sum(m.conversionValue) as conversionValue
              from MetricSnapshot m
             where m.agencyId = :agencyId
               and m.adAccountId in :accountIds
               and m.metricDate between :from and :to
             group by m.metricDate
             order by m.metricDate
            """)
    List<DailyTotals> dailyTotals(@Param("agencyId") UUID agencyId, @Param("accountIds") Collection<UUID> accountIds,
                                  @Param("from") LocalDate from, @Param("to") LocalDate to);

    @Query("""
            select m.adAccountId as adAccountId,
                   m.campaignExternalId as campaignId,
                   max(m.campaignName) as campaignName,
                   sum(m.spend) as spend,
                   sum(m.impressions) as impressions,
                   sum(m.clicks) as clicks,
                   sum(m.conversions) as conversions,
                   sum(m.conversionValue) as conversionValue
              from MetricSnapshot m
             where m.agencyId = :agencyId
               and m.adAccountId in :accountIds
               and m.metricDate between :from and :to
             group by m.adAccountId, m.campaignExternalId
            """)
    List<CampaignTotals> campaignTotals(@Param("agencyId") UUID agencyId,
                                        @Param("accountIds") Collection<UUID> accountIds,
                                        @Param("from") LocalDate from, @Param("to") LocalDate to);
}