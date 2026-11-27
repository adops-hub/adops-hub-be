package adops.adops_hub.service.impl;

import adops.adops_hub.config.JwtProperties;
import adops.adops_hub.dto.TokenResponse;
import adops.adops_hub.exception.InvalidRefreshTokenException;
import adops.adops_hub.model.AppUser;
import adops.adops_hub.model.RefreshToken;
import adops.adops_hub.repository.AppUserRepository;
import adops.adops_hub.repository.RefreshTokenRepository;
import adops.adops_hub.service.RefreshTokenService;
import adops.adops_hub.service.TokenService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.security.SecureRandom;
import java.time.Clock;
import java.time.Instant;
import java.util.Base64;
import java.util.HexFormat;
import java.util.Optional;
import java.util.UUID;

@Slf4j
@Service
@RequiredArgsConstructor
public class RefreshTokenServiceImpl implements RefreshTokenService {

    private static final int TOKEN_BYTES = 32;

    private final RefreshTokenRepository repository;
    private final AppUserRepository userRepository;
    private final TokenService tokenService;
    private final JwtProperties properties;
    private final Clock clock;

    private final SecureRandom secureRandom = new SecureRandom();

    @Override
    @Transactional
    public String startSession(AppUser user) {
        return persistNewToken(user.getId(), UUID.randomUUID());
    }

    // noRollbackFor: on reuse we revoke the family and THEN throw; the revocation must be committed.
    @Override
    @Transactional(noRollbackFor = InvalidRefreshTokenException.class)
    public TokenResponse rotate(String rawToken) {
        Instant now = Instant.now(clock);

        RefreshToken current = repository.findByTokenHash(hash(rawToken))
                .orElseThrow(InvalidRefreshTokenException::new);

        if (current.getRevokedAt() != null) {
            repository.revokeFamily(current.getFamilyId(), now);
            log.warn("Refresh token reuse detected, session revoked: userId={}, familyId={}",
                    current.getUserId(), current.getFamilyId());
            throw new InvalidRefreshTokenException();
        }

        if (!current.getExpiresAt().isAfter(now)) {
            throw new InvalidRefreshTokenException();
        }

        // The id comes from our own refresh_token row, so a plain findById is safe here.
        Optional<AppUser> user = userRepository.findById(current.getUserId()).filter(AppUser::isActive);
        if (user.isEmpty()) {
            repository.revokeFamily(current.getFamilyId(), now);
            log.warn("Refresh refused for missing or inactive user: userId={}", current.getUserId());
            throw new InvalidRefreshTokenException();
        }

        current.setRevokedAt(now);
        String next = persistNewToken(current.getUserId(), current.getFamilyId());
        return tokenService.issueAccessToken(user.get(), next);
    }

    @Override
    @Transactional
    public void revoke(String rawToken) {
        repository.findByTokenHash(hash(rawToken))
                .ifPresent(token -> repository.revokeFamily(token.getFamilyId(), Instant.now(clock)));
    }

    private String persistNewToken(UUID userId, UUID familyId) {
        byte[] bytes = new byte[TOKEN_BYTES];
        secureRandom.nextBytes(bytes);
        String raw = Base64.getUrlEncoder().withoutPadding().encodeToString(bytes);

        RefreshToken entity = new RefreshToken();
        entity.setUserId(userId);
        entity.setFamilyId(familyId);
        entity.setTokenHash(hash(raw));
        entity.setExpiresAt(Instant.now(clock).plus(properties.refreshTokenTtl()));
        repository.save(entity);
        return raw;
    }

    private static String hash(String rawToken) {
        try {
            byte[] digest = MessageDigest.getInstance("SHA-256")
                    .digest(rawToken.getBytes(StandardCharsets.UTF_8));
            return HexFormat.of().formatHex(digest);
        } catch (NoSuchAlgorithmException e) {
            throw new IllegalStateException("SHA-256 is not available", e);
        }
    }
}