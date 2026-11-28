package adops.adops_hub.integration;

import adops.adops_hub.enums.Platform;
import org.springframework.stereotype.Component;

import java.util.EnumMap;
import java.util.List;
import java.util.Map;

@Component
public class AdPlatformRegistry {

    private final Map<Platform, AdPlatformClient> clients;

    public AdPlatformRegistry(List<AdPlatformClient> available) {
        Map<Platform, AdPlatformClient> byPlatform = new EnumMap<>(Platform.class);
        for (AdPlatformClient client : available) {
            if (byPlatform.put(client.platform(), client) != null) {
                throw new IllegalStateException("More than one adapter for " + client.platform());
            }
        }
        for (Platform platform : Platform.values()) {
            if (!byPlatform.containsKey(platform)) {
                throw new IllegalStateException(
                        "No adapter configured for " + platform + " (check app.platforms.mode)");
            }
        }
        this.clients = Map.copyOf(byPlatform);
    }

    public AdPlatformClient forPlatform(Platform platform) {
        return clients.get(platform);
    }
}