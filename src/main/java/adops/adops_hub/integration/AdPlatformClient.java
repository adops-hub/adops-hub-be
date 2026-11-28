package adops.adops_hub.integration;

import adops.adops_hub.enums.Platform;

/**
 * The port: everything the hub needs from an ad platform.
 * Methods are added step by step (metrics in step 7, actions in step 9).
 */
public interface AdPlatformClient {

    Platform platform();

    /**
     * Checks that the account exists and that we can reach it.
     *
     * @throws PlatformException when it does not exist, the authorization expired or the platform is down
     */
    AccountInfo fetchAccount(String externalAccountId);
}