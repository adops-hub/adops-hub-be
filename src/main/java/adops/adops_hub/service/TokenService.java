package adops.adops_hub.service;

import adops.adops_hub.dto.TokenResponse;
import adops.adops_hub.model.AppUser;

public interface TokenService {

    TokenResponse issueAccessToken(AppUser user, String refreshToken);
}