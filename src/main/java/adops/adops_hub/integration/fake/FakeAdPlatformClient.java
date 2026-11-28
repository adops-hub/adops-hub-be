package adops.adops_hub.integration.fake;

import adops.adops_hub.enums.Platform;
import adops.adops_hub.integration.AccountInfo;
import adops.adops_hub.integration.AdPlatformClient;
import adops.adops_hub.integration.PlatformException;
import adops.adops_hub.integration.PlatformException.Reason;

import java.time.ZoneId;

/**
 * Stand-in for the real Meta and Google adapters.
 * The last four characters of the account id decide the outcome, so every failure can be provoked on demand:
 * 0000 = account not found, 9999 = authorization expired, 8888 = platform unavailable, anything else = success.
 */
public class FakeAdPlatformClient implements AdPlatformClient {

    private final Platform platform;

    public FakeAdPlatformClient(Platform platform) {
        this.platform = platform;
    }

    @Override
    public Platform platform() {
        return platform;
    }

    @Override
    public AccountInfo fetchAccount(String externalAccountId) {
        String suffix = externalAccountId.substring(Math.max(0, externalAccountId.length() - 4));
        return switch (suffix) {
            case "0000" -> throw new PlatformException(Reason.ACCOUNT_NOT_FOUND,
                    "Account " + externalAccountId + " was not found on " + platform);
            case "9999" -> throw new PlatformException(Reason.AUTHORIZATION_EXPIRED,
                    "Authorization for " + platform + " has expired");
            case "8888" -> throw new PlatformException(Reason.UNAVAILABLE,
                    platform + " is temporarily unavailable");
            default -> new AccountInfo(
                    externalAccountId,
                    "Conta fake %s %s".formatted(platform, suffix),
                    "BRL",
                    ZoneId.of("America/Sao_Paulo"));
        };
    }
}