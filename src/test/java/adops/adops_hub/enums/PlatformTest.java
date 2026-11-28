package adops.adops_hub.enums;

import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class PlatformTest {

    @Test
    void metaAcceptsActPrefixedIds() {
        assertThat(Platform.META.accepts("act_123456789")).isTrue();
    }

    @ParameterizedTest
    @ValueSource(strings = {"123456789", "act_", "act_12", "ACT_123456789 "})
    void metaRejectsOtherFormats(String id) {
        assertThat(Platform.META.accepts(id)).isFalse();
    }

    @Test
    void googleAcceptsDashedCustomerIds() {
        assertThat(Platform.GOOGLE.accepts("123-456-7890")).isTrue();
    }

    @ParameterizedTest
    @ValueSource(strings = {"1234567890", "123-456-789", "abc-def-ghij"})
    void googleRejectsOtherFormats(String id) {
        assertThat(Platform.GOOGLE.accepts(id)).isFalse();
    }
}