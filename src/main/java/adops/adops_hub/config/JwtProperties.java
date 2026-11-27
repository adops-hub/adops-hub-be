package adops.adops_hub.config;

import org.springframework.boot.context.properties.ConfigurationProperties;

import javax.crypto.SecretKey;
import javax.crypto.spec.SecretKeySpec;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.util.Objects;

@ConfigurationProperties(prefix = "app.security.jwt")
public record JwtProperties(String secret, String issuer, Duration accessTokenTtl, Duration refreshTokenTtl) {

    private static final int MIN_SECRET_BYTES = 32;

    public JwtProperties {
        Objects.requireNonNull(secret, "app.security.jwt.secret must be set");
        Objects.requireNonNull(issuer, "app.security.jwt.issuer must be set");
        Objects.requireNonNull(accessTokenTtl, "app.security.jwt.access-token-ttl must be set");
        Objects.requireNonNull(refreshTokenTtl, "app.security.jwt.refresh-token-ttl must be set");
        if (secret.getBytes(StandardCharsets.UTF_8).length < MIN_SECRET_BYTES) {
            throw new IllegalArgumentException("app.security.jwt.secret must have at least 32 bytes");
        }
    }

    public SecretKey secretKey() {
        return new SecretKeySpec(secret.getBytes(StandardCharsets.UTF_8), "HmacSHA256");
    }

    @Override
    public String toString() {
        return "JwtProperties[issuer=%s, accessTokenTtl=%s, refreshTokenTtl=%s]"
                .formatted(issuer, accessTokenTtl, refreshTokenTtl);
    }
}