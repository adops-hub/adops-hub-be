package adops.adops_hub.service;

import adops.adops_hub.dto.LoginRequest;
import adops.adops_hub.dto.TokenResponse;

public interface AuthService {

    TokenResponse login(LoginRequest request);
}