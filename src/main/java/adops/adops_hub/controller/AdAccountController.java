package adops.adops_hub.controller;

import adops.adops_hub.config.CommonErrorResponses;
import adops.adops_hub.config.CurrentAgencyId;
import adops.adops_hub.config.OpenApiConfig;
import adops.adops_hub.config.SecuredErrorResponses;
import adops.adops_hub.dto.AdAccountCreateRequest;
import adops.adops_hub.dto.AdAccountResponse;
import adops.adops_hub.dto.PageResponse;
import adops.adops_hub.dto.SyncResponse;
import adops.adops_hub.enums.Platform;
import adops.adops_hub.service.AdAccountService;
import adops.adops_hub.service.MetricSyncService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springdoc.core.annotations.ParameterObject;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.util.UUID;

@RestController
@RequestMapping("/api/v1/ad-accounts")
@RequiredArgsConstructor
@Tag(name = "Ad accounts", description = "Meta and Google ad accounts connected to the agency's clients")
@SecurityRequirement(name = OpenApiConfig.BEARER_AUTH)
@CommonErrorResponses
@SecuredErrorResponses
public class AdAccountController {

    private final AdAccountService adAccountService;
    private final MetricSyncService metricSyncService;

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @PreAuthorize("hasAnyRole('ADMIN', 'MANAGER')")
    @Operation(
            summary = "Connect an ad account",
            description = "Requires role ADMIN or MANAGER. The hub first asks the platform whether the account exists "
                    + "and is reachable. The account currency must match the client currency.")
    @ApiResponses({
            @ApiResponse(responseCode = "201", description = "Account connected"),
            @ApiResponse(responseCode = "404", description = "Client not found"),
            @ApiResponse(responseCode = "409", description = "Already connected, or currency differs from the client"),
            @ApiResponse(responseCode = "422", description = "The platform does not know the account or the authorization expired"),
            @ApiResponse(responseCode = "503", description = "The platform is temporarily unavailable")
    })
    public AdAccountResponse connect(@CurrentAgencyId UUID agencyId,
                                     @Valid @RequestBody AdAccountCreateRequest request) {
        return adAccountService.connect(agencyId, request);
    }

    @GetMapping
    @ResponseStatus(HttpStatus.OK)
    @Operation(summary = "List ad accounts", description = "Any signed-in user. Optional filters: client and platform.")
    public PageResponse<AdAccountResponse> list(
            @CurrentAgencyId UUID agencyId,
            @Parameter(description = "Only accounts of this client") @RequestParam(required = false) UUID clientId,
            @Parameter(description = "Only accounts of this platform") @RequestParam(required = false) Platform platform,
            @ParameterObject @PageableDefault(sort = "createdAt", direction = Sort.Direction.DESC) Pageable pageable) {
        return adAccountService.findAll(agencyId, clientId, platform, pageable);
    }

    @GetMapping("/{id}")
    @ResponseStatus(HttpStatus.OK)
    @Operation(summary = "Get an ad account")
    @ApiResponses(@ApiResponse(responseCode = "404", description = "Ad account not found"))
    public AdAccountResponse get(@CurrentAgencyId UUID agencyId, @PathVariable UUID id) {
        return adAccountService.findById(agencyId, id);
    }

    @PostMapping("/{id}/check")
    @ResponseStatus(HttpStatus.OK)
    @PreAuthorize("hasAnyRole('ADMIN', 'MANAGER')")
    @Operation(
            summary = "Check the connection",
            description = "Requires role ADMIN or MANAGER. Asks the platform again and updates the status: "
                    + "CONNECTED, EXPIRED (authorization) or ERROR (account not found). "
                    + "If the platform is down, returns 503 and keeps the last status.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Status refreshed"),
            @ApiResponse(responseCode = "404", description = "Ad account not found"),
            @ApiResponse(responseCode = "503", description = "The platform is temporarily unavailable")
    })
    public AdAccountResponse check(@CurrentAgencyId UUID agencyId, @PathVariable UUID id) {
        return adAccountService.checkConnection(agencyId, id);
    }

    @PostMapping("/{id}/sync")
    @ResponseStatus(HttpStatus.OK)
    @PreAuthorize("hasAnyRole('ADMIN', 'MANAGER')")
    @Operation(
            summary = "Sync metrics now",
            description = "Requires role ADMIN or MANAGER. Fetches daily campaign metrics for the last N days "
                    + "(today included, client time zone) and stores them. Safe to repeat: existing days are refreshed.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Metrics stored"),
            @ApiResponse(responseCode = "400", description = "days outside 1 to 90"),
            @ApiResponse(responseCode = "404", description = "Ad account not found"),
            @ApiResponse(responseCode = "409", description = "The account is not in CONNECTED status"),
            @ApiResponse(responseCode = "422", description = "The platform does not know the account or the authorization expired"),
            @ApiResponse(responseCode = "503", description = "The platform is temporarily unavailable")
    })
    public SyncResponse sync(@CurrentAgencyId UUID agencyId, @PathVariable UUID id,
                             @Parameter(description = "How many days back, today included (1 to 90)")
                             @RequestParam(defaultValue = "7") int days) {
        return metricSyncService.sync(agencyId, id, days);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @PreAuthorize("hasAnyRole('ADMIN', 'MANAGER')")
    @Operation(summary = "Disconnect an ad account", description = "Requires role ADMIN or MANAGER. Also deletes the account's synced metrics.")
    @ApiResponses(@ApiResponse(responseCode = "404", description = "Ad account not found"))
    public void disconnect(@CurrentAgencyId UUID agencyId, @PathVariable UUID id) {
        adAccountService.disconnect(agencyId, id);
    }
}