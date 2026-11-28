package adops.adops_hub.enums;

/**
 * What a rule measures. Money and counts are totals over the window; CTR, CPC, CPA and ROAS are
 * ratios computed from those totals (CTR is a fraction: 0.02 means 2%).
 */
public enum RuleMetric {
    SPEND,
    IMPRESSIONS,
    CLICKS,
    CONVERSIONS,
    CTR,
    CPC,
    CPA,
    ROAS
}