package adops.adops_hub.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.UUID;

@Entity
@Table(name = "metric_snapshot")
@Getter
@Setter
public class MetricSnapshot extends BaseEntity {

    @Column(name = "agency_id", nullable = false, updatable = false)
    private UUID agencyId;

    @Column(name = "ad_account_id", nullable = false, updatable = false)
    private UUID adAccountId;

    @Column(name = "campaign_external_id", nullable = false, updatable = false, length = 64)
    private String campaignExternalId;

    @Column(name = "campaign_name", nullable = false, length = 200)
    private String campaignName;

    @Column(name = "metric_date", nullable = false, updatable = false)
    private LocalDate metricDate;

    @Column(name = "spend", nullable = false, precision = 14, scale = 2)
    private BigDecimal spend;

    @Column(name = "impressions", nullable = false)
    private long impressions;

    @Column(name = "clicks", nullable = false)
    private long clicks;

    @Column(name = "conversions", nullable = false, precision = 14, scale = 2)
    private BigDecimal conversions;

    @Column(name = "conversion_value", nullable = false, precision = 14, scale = 2)
    private BigDecimal conversionValue;
}