package adops.adops_hub.integration;

import java.time.ZoneId;

/** What a platform tells us about an ad account. */
public record AccountInfo(String externalAccountId, String name, String currencyCode, ZoneId timezone) {
}