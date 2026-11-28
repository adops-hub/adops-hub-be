package adops.adops_hub.integration.fake;

import adops.adops_hub.enums.Platform;
import adops.adops_hub.integration.AdPlatformClient;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration(proxyBeanMethods = false)
@ConditionalOnProperty(prefix = "app.platforms", name = "mode", havingValue = "fake")
public class FakePlatformConfig {

    @Bean
    public AdPlatformClient fakeMetaClient() {
        return new FakeAdPlatformClient(Platform.META);
    }

    @Bean
    public AdPlatformClient fakeGoogleClient() {
        return new FakeAdPlatformClient(Platform.GOOGLE);
    }
}