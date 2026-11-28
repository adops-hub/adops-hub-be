package adops.adops_hub.enums;

public enum ConnectionStatus {
    CONNECTED,
    EXPIRED,
    ERROR;

    public boolean canSync() {
        return this == CONNECTED;
    }
}
