package adops.adops_hub.integration.fake;

import adops.adops_hub.enums.Platform;
import adops.adops_hub.integration.AccountInfo;
import adops.adops_hub.integration.PlatformException;
import adops.adops_hub.integration.PlatformException.Reason;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class FakeAdPlatformClientTest {

    private final FakeAdPlatformClient meta = new FakeAdPlatformClient(Platform.META);
    private final FakeAdPlatformClient google = new FakeAdPlatformClient(Platform.GOOGLE);

    @Test
    void returnsInfoForAnOrdinaryMetaId() {
        AccountInfo info = meta.fetchAccount("act_1234567");

        assertThat(info.externalAccountId()).isEqualTo("act_1234567");
        assertThat(info.name()).isEqualTo("Conta fake META 4567");
        assertThat(info.currencyCode()).isEqualTo("BRL");
        assertThat(info.timezone().getId()).isEqualTo("America/Sao_Paulo");
    }

    @Test
    void returnsInfoForAnOrdinaryGoogleId() {
        AccountInfo info = google.fetchAccount("123-456-7890");

        assertThat(info.name()).isEqualTo("Conta fake GOOGLE 7890");
    }

    @Test
    void accountNotFound() {
        assertThatThrownBy(() -> meta.fetchAccount("act_1230000"))
                .isInstanceOfSatisfying(PlatformException.class,
                        e -> assertThat(e.getReason()).isEqualTo(Reason.ACCOUNT_NOT_FOUND));
    }

    @Test
    void authorizationExpired() {
        assertThatThrownBy(() -> google.fetchAccount("123-456-9999"))
                .isInstanceOfSatisfying(PlatformException.class,
                        e -> assertThat(e.getReason()).isEqualTo(Reason.AUTHORIZATION_EXPIRED));
    }

    @Test
    void platformUnavailable() {
        assertThatThrownBy(() -> meta.fetchAccount("act_1238888"))
                .isInstanceOfSatisfying(PlatformException.class,
                        e -> assertThat(e.getReason()).isEqualTo(Reason.UNAVAILABLE));
    }
}