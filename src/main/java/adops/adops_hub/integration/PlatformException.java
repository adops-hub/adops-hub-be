package adops.adops_hub.integration;

public class PlatformException extends RuntimeException {

    public enum Reason {
        ACCOUNT_NOT_FOUND,
        AUTHORIZATION_EXPIRED,
        UNAVAILABLE
    }

    private final Reason reason;

    public PlatformException(Reason reason, String message) {
        super(message);
        this.reason = reason;
    }

    public Reason getReason() {
        return reason;
    }
}