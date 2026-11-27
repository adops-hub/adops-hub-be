package adops.adops_hub.service.impl;

import adops.adops_hub.dto.LoginRequest;
import adops.adops_hub.dto.TokenResponse;
import adops.adops_hub.exception.InvalidCredentialsException;
import adops.adops_hub.model.AppUser;
import adops.adops_hub.repository.AppUserRepository;
import adops.adops_hub.service.AuthService;
import adops.adops_hub.service.TokenService;
import jakarta.annotation.PostConstruct;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;

@Slf4j
@Service
@RequiredArgsConstructor
public class AuthServiceImpl implements AuthService {

    private final AppUserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final TokenService tokenService;

    private String dummyHash;

    @PostConstruct
    void init() {
        dummyHash = passwordEncoder.encode("not-a-real-password");
    }

    @Override
    @Transactional(readOnly = true)
    public TokenResponse login(LoginRequest request) {
        Optional<AppUser> candidate = userRepository.findByEmailIgnoreCase(request.email());

        // Always run one hash comparison, even for unknown e-mails, so the response time does not reveal them.
        String hash = candidate.map(AppUser::getPasswordHash).orElse(dummyHash);
        boolean passwordMatches = passwordEncoder.matches(request.password(), hash);

        AppUser user = candidate
                .filter(AppUser::isActive)
                .filter(found -> passwordMatches)
                .orElseThrow(InvalidCredentialsException::new);

        log.info("User signed in: id={}, agencyId={}", user.getId(), user.getAgencyId());
        return tokenService.issueAccessToken(user);
    }
}