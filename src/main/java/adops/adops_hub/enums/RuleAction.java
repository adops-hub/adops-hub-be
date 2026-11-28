package adops.adops_hub.enums;

public enum RuleAction {
    ALERT(false),
    PAUSE_CAMPAIGN(false),
    DECREASE_BUDGET(true),
    INCREASE_BUDGET(true);

    private final boolean needsPercent;

    RuleAction(boolean needsPercent) {
        this.needsPercent = needsPercent;
    }

    public boolean needsPercent() {
        return needsPercent;
    }
}