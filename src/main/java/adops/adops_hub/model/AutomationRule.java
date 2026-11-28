package adops.adops_hub.model;

import adops.adops_hub.enums.ComparisonOperator;
import adops.adops_hub.enums.RuleAction;
import adops.adops_hub.enums.RuleMetric;
import adops.adops_hub.enums.RuleMode;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "automation_rule")
@Getter
@Setter
public class AutomationRule extends BaseEntity {

    @Column(name = "agency_id", nullable = false, updatable = false)
    private UUID agencyId;

    @Column(name = "client_id", nullable = false, updatable = false)
    private UUID clientId;

    @Column(name = "name", nullable = false, length = 150)
    private String name;

    @Enumerated(EnumType.STRING)
    @Column(name = "metric", nullable = false, length = 20)
    private RuleMetric metric;

    @Enumerated(EnumType.STRING)
    @Column(name = "operator", nullable = false, length = 30)
    private ComparisonOperator operator;

    @Column(name = "threshold", nullable = false, precision = 14, scale = 4)
    private BigDecimal threshold;

    @Column(name = "window_days", nullable = false)
    private int windowDays;

    @Enumerated(EnumType.STRING)
    @Column(name = "action", nullable = false, length = 30)
    private RuleAction action;

    @Column(name = "action_percent", precision = 5, scale = 2)
    private BigDecimal actionPercent;

    @Enumerated(EnumType.STRING)
    @Column(name = "mode", nullable = false, length = 30)
    private RuleMode mode;

    @Column(name = "enabled", nullable = false)
    private boolean enabled;

    @Column(name = "last_simulated_at")
    private Instant lastSimulatedAt;
}