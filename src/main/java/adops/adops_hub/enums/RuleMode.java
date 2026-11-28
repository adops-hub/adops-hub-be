package adops.adops_hub.enums;

public enum RuleMode {
    /** Only simulates: records what would have happened and changes nothing. */
    DRY_RUN,
    /** Evaluates for real and notifies people. Changes nothing in the ad accounts. */
    ALERT_ONLY,
    /** Evaluates for real and proposes the action for a person to approve. */
    REQUIRES_APPROVAL;

    public boolean isLive() {
        return this != DRY_RUN;
    }
}