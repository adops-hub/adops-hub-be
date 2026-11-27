package adops.adops_hub.controller;

import adops.adops_hub.config.CommonErrorResponses;
import adops.adops_hub.config.OpenApiConfig;
import adops.adops_hub.dto.CurrentUserResponse;
import adops.adops_hub.dto.LoginRequest;
import adops.adops_hub.dto.RefreshTokenRequest;
import adops.adops_hub.dto.TokenResponse;
import adops.adops_hub.service.AuthService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/auth")
@RequiredArgsConstructor
@Tag(name = "Authentication", description = "Sign in, renew the session, sign out and inspect the current identity")
@CommonErrorResponses
public class AuthController {

    private final AuthService authService;

    @PostMapping("/login")
    @ResponseStatus(HttpStatus.OK)
    @Operation(
            summary = "Sign in",
            description = "Exchanges an e-mail and a password for an access token (15 min) and a refresh token (7 days). "
                    + "Unknown e-mail, wrong password and inactive user all return the same 401, on purpose.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Signed in"),
            @ApiResponse(responseCode = "401", description = "Invalid e-mail or password",
                    content = @Content(schema = @Schema(implementation = ProblemDetail.class)))
    })
    public TokenResponse login(@Valid @RequestBody LoginRequest request) {
        return authService.login(request);
    }

    @PostMapping("/refresh")
    @ResponseStatus(HttpStatus.OK)
    @Operation(
            summary = "Renew the session",
            description = "Consumes a refresh token and returns a new access token and a NEW refresh token. "
                    + "Each refresh token works once: presenting a used one revokes the whole session.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "New token pair"),
            @ApiResponse(responseCode = "401", description = "Invalid, expired, revoked or already used refresh token",
                    content = @Content(schema = @Schema(implementation = ProblemDetail.class)))
    })
    public TokenResponse refresh(@Valid @RequestBody RefreshTokenRequest request) {
        return authService.refresh(request);
    }

    @PostMapping("/logout")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @Operation(
            summary = "Sign out",
            description = "Revokes the session the refresh token belongs to. Idempotent: unknown tokens also return 204. "
                    + "Access tokens already issued stay valid until they expire (up to 15 minutes).")
    @ApiResponses({
            @ApiResponse(responseCode = "204", description = "Session ended")
    })
    public void logout(@Valid @RequestBody RefreshTokenRequest request) {
        authService.logout(request);
    }

    @GetMapping("/me")
    @ResponseStatus(HttpStatus.OK)
    @Operation(
            summary = "Get the signed-in identity",
            description = "Returns the user, agency and role carried by the access token. Requires a valid Bearer token.",
            security = @SecurityRequirement(name = OpenApiConfig.BEARER_AUTH))
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Identity of the token"),
            @ApiResponse(responseCode = "401", description = "Missing, invalid or expired token")
    })
    public CurrentUserResponse me(@AuthenticationPrincipal Jwt jwt) {
        return CurrentUserResponse.from(jwt);
    }
}