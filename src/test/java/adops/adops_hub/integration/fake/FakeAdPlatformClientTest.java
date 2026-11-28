package adops.adops_hub.integration.fake;

import adops.adops_hub.enums.Platform;
import adops.adops_hub.integration.AccountInfo;
import adops.adops_hub.integration.DailyCampaignMetrics;
import adops.adops_hub.integration.PlatformException;
import adops.adops_hub.integration.PlatformException.Reason;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class FakeAdPlatformClientTest {

    private static final LocalDate DAY_1 = LocalDate.of(2026, 11, 1);
    private static final LocalDate DAY_7 = LocalDate.of(2026, 11, 7);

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

    @Test
    void returnsThreeCampaignsPerDay() {
        List<DailyCampaignMetrics> rows = meta.fetchDailyMetrics("act_1234567", DAY_1, DAY_7);

        assertThat(rows).hasSize(7 * 3);
        assertThat(rows).extracting(DailyCampaignMetrics::campaignId).containsOnly("cmp-001", "cmp-002", "cmp-003");
    }

    @Test
    void sameInputAlwaysProducesTheSameNumbers() {
        List<DailyCampaignMetrics> first = meta.fetchDailyMetrics("act_1234567", DAY_1, DAY_7);
        List<DailyCampaignMetrics> second = meta.fetchDailyMetrics("act_1234567", DAY_1, DAY_7);

        assertThat(first).isEqualTo(second);
    }

    @Test
    void differentAccountsGetDifferentNumbers() {
        List<DailyCampaignMetrics> one = meta.fetchDailyMetrics("act_1234567", DAY_1, DAY_1);
        List<DailyCampaignMetrics> other = meta.fetchDailyMetrics("act_7654321", DAY_1, DAY_1);

        assertThat(one).isNotEqualTo(other);
    }

    @Test
    void valuesAreCoherent() {
        List<DailyCampaignMetrics> rows = meta.fetchDailyMetrics("act_1234567", DAY_1, LocalDate.of(2026, 11, 30));

        assertThat(rows).allSatisfy(row -> {
            assertThat(row.impressions()).isPositive();
            assertThat(row.clicks()).isBetween(0L, row.impressions());
            assertThat(row.spend()).isGreaterThanOrEqualTo(BigDecimal.ZERO);
            assertThat(row.spend().scale()).isEqualTo(2);
            assertThat(row.conversions()).isGreaterThanOrEqualTo(BigDecimal.ZERO);
            assertThat(row.conversionValue()).isGreaterThanOrEqualTo(BigDecimal.ZERO);
        });
    }

    @Test
    void emptyRangeProducesNoRows() {
        assertThat(meta.fetchDailyMetrics("act_1234567", DAY_7, DAY_1)).isEmpty();
    }

    @Test
    void metricsFailLikeTheAccountLookup() {
        assertThatThrownBy(() -> meta.fetchDailyMetrics("act_1239999", DAY_1, DAY_7))
                .isInstanceOfSatisfying(PlatformException.class,
                        e -> assertThat(e.getReason()).isEqualTo(Reason.AUTHORIZATION_EXPIRED));
    }

    @Test
    void metricsOfAMissingAccount() {
        assertThatThrownBy(() -> google.fetchDailyMetrics("123-456-0000", DAY_1, DAY_7))
                .isInstanceOfSatisfying(PlatformException.class,
                        e -> assertThat(e.getReason()).isEqualTo(Reason.ACCOUNT_NOT_FOUND));
    }
}