package adops.adops_hub.integration;

import adops.adops_hub.enums.Platform;
import adops.adops_hub.integration.fake.FakeAdPlatformClient;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class AdPlatformRegistryTest {

    @Test
    void resolvesEachPlatform() {
        AdPlatformRegistry registry = new AdPlatformRegistry(List.of(
                new FakeAdPlatformClient(Platform.META),
                new FakeAdPlatformClient(Platform.GOOGLE)));

        assertThat(registry.forPlatform(Platform.META).platform()).isEqualTo(Platform.META);
        assertThat(registry.forPlatform(Platform.GOOGLE).platform()).isEqualTo(Platform.GOOGLE);
    }

    @Test
    void failsFastWhenAnAdapterIsMissing() {
        assertThatThrownBy(() -> new AdPlatformRegistry(List.of(new FakeAdPlatformClient(Platform.META))))
                .isInstanceOf(IllegalStateException.class)
                .hasMessageContaining("GOOGLE");
    }

    @Test
    void rejectsTwoAdaptersForTheSamePlatform() {
        assertThatThrownBy(() -> new AdPlatformRegistry(List.of(
                new FakeAdPlatformClient(Platform.META),
                new FakeAdPlatformClient(Platform.META),
                new FakeAdPlatformClient(Platform.GOOGLE))))
                .isInstanceOf(IllegalStateException.class)
                .hasMessageContaining("META");
    }
}