package adops.adops_hub.integration;

import adops.adops_hub.enums.Platform;

import java.time.LocalDate;
import java.util.List;

/**
 * The port: everything the hub needs from an ad platform.
 * Methods are added step by step (actions in step 9).
 */
public interface AdPlatformClient {

    Platform platform();

    /**
     * Checks that the account exists and that we can reach it.
     *
     * @throws PlatformException when it does not exist, the authorization expired or the platform is down
     */
    AccountInfo fetchAccount(String externalAccountId);

    /**
     * One row per campaign per day, for the inclusive range [from, to], with days in the account's time zone.
     *
     * @throws PlatformException when it does not exist, the authorization expired or the platform is down
     */
    List<DailyCampaignMetrics> fetchDailyMetrics(String externalAccountId, LocalDate from, LocalDate to);
}