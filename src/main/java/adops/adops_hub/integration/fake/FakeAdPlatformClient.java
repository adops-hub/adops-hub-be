package adops.adops_hub.integration.fake;

import adops.adops_hub.enums.Platform;
import adops.adops_hub.integration.AccountInfo;
import adops.adops_hub.integration.AdPlatformClient;
import adops.adops_hub.integration.DailyCampaignMetrics;
import adops.adops_hub.integration.PlatformException;
import adops.adops_hub.integration.PlatformException.Reason;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;

/**
 * Stand-in for the real Meta and Google adapters.
 * The last four characters of the account id decide the outcome, so every failure can be provoked on demand:
 * 0000 = account not found, 9999 = authorization expired, 8888 = platform unavailable, anything else = success.
 * Metrics are deterministic: the same account, campaign and day always produce the same numbers.
 */
public class FakeAdPlatformClient implements AdPlatformClient {

    private record FakeCampaign(String id, String name) {
    }

    private static final List<FakeCampaign> CAMPAIGNS = List.of(
            new FakeCampaign("cmp-001", "Prospecção - Topo de funil"),
            new FakeCampaign("cmp-002", "Remarketing"),
            new FakeCampaign("cmp-003", "Marca"));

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
        ensureReachable(externalAccountId);
        return new AccountInfo(
                externalAccountId,
                "Conta fake %s %s".formatted(platform, lastFour(externalAccountId)),
                "BRL",
                ZoneId.of("America/Sao_Paulo"));
    }

    @Override
    public List<DailyCampaignMetrics> fetchDailyMetrics(String externalAccountId, LocalDate from, LocalDate to) {
        ensureReachable(externalAccountId);
        List<DailyCampaignMetrics> rows = new ArrayList<>();
        for (LocalDate day = from; !day.isAfter(to); day = day.plusDays(1)) {
            for (FakeCampaign campaign : CAMPAIGNS) {
                rows.add(generate(externalAccountId, campaign, day));
            }
        }
        return rows;
    }

    private DailyCampaignMetrics generate(String externalAccountId, FakeCampaign campaign, LocalDate day) {
        // String.hashCode and Random are both fully specified, so the numbers are stable across runs and machines.
        Random random = new Random((externalAccountId + "|" + campaign.id() + "|" + day).hashCode());

        long impressions = 1_000 + random.nextInt(9_000);
        long clicks = Math.round(impressions * (0.01 + random.nextDouble() * 0.03));
        BigDecimal costPerClick = BigDecimal.valueOf(0.5 + random.nextDouble() * 1.5);
        BigDecimal spend = costPerClick.multiply(BigDecimal.valueOf(clicks)).setScale(2, RoundingMode.HALF_UP);
        long conversions = Math.round(clicks * (0.02 + random.nextDouble() * 0.06));
        BigDecimal valuePerConversion = BigDecimal.valueOf(40 + random.nextInt(80));
        BigDecimal conversionValue = valuePerConversion
                .multiply(BigDecimal.valueOf(conversions)).setScale(2, RoundingMode.HALF_UP);

        return new DailyCampaignMetrics(
                campaign.id(),
                campaign.name(),
                day,
                spend,
                impressions,
                clicks,
                BigDecimal.valueOf(conversions).setScale(2, RoundingMode.HALF_UP),
                conversionValue);
    }

    private void ensureReachable(String externalAccountId) {
        switch (lastFour(externalAccountId)) {
            case "0000" -> throw new PlatformException(Reason.ACCOUNT_NOT_FOUND,
                    "Account " + externalAccountId + " was not found on " + platform);
            case "9999" -> throw new PlatformException(Reason.AUTHORIZATION_EXPIRED,
                    "Authorization for " + platform + " has expired");
            case "8888" -> throw new PlatformException(Reason.UNAVAILABLE,
                    platform + " is temporarily unavailable");
            default -> {
                // reachable
            }
        }
    }

    private static String lastFour(String externalAccountId) {
        return externalAccountId.substring(Math.max(0, externalAccountId.length() - 4));
    }
}