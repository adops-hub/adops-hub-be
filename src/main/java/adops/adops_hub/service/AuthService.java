package adops.adops_hub.service;

import adops.adops_hub.dto.LoginRequest;
import adops.adops_hub.dto.RefreshTokenRequest;
import adops.adops_hub.dto.TokenResponse;

public interface AuthService {

    TokenResponse login(LoginRequest request);

    TokenResponse refresh(RefreshTokenRequest request);

    void logout(RefreshTokenRequest request);
}