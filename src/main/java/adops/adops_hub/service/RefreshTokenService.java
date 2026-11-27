package adops.adops_hub.service;

import adops.adops_hub.dto.TokenResponse;
import adops.adops_hub.model.AppUser;

public interface RefreshTokenService {

    /** Starts a new session (new family) and returns the raw refresh token. */
    String startSession(AppUser user);

    /** Consumes a refresh token and returns a brand-new pair. */
    TokenResponse rotate(String rawToken);

    /** Ends the session the token belongs to. Idempotent; unknown tokens are ignored. */
    void revoke(String rawToken);
}