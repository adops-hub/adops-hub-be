package adops.adops_hub.controller;

import adops.adops_hub.config.CommonErrorResponses;
import adops.adops_hub.config.CurrentAgencyId;
import adops.adops_hub.config.OpenApiConfig;
import adops.adops_hub.config.SecuredErrorResponses;
import adops.adops_hub.dto.AgencyRequest;
import adops.adops_hub.dto.AgencyResponse;
import adops.adops_hub.service.AgencyService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.util.UUID;

@RestController
@RequestMapping("/api/v1/agency")
@RequiredArgsConstructor
@Tag(name = "Current agency", description = "The agency of the signed-in user")
@SecurityRequirement(name = OpenApiConfig.BEARER_AUTH)
@CommonErrorResponses
@SecuredErrorResponses
public class CurrentAgencyController {

    private final AgencyService agencyService;

    @GetMapping
    @ResponseStatus(HttpStatus.OK)
    @Operation(summary = "Get my agency", description = "Any signed-in user. The agency comes from the access token.")
    public AgencyResponse get(@CurrentAgencyId UUID agencyId) {
        return agencyService.findById(agencyId);
    }

    @PutMapping
    @ResponseStatus(HttpStatus.OK)
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Update my agency", description = "Requires role ADMIN.")
    public AgencyResponse update(@CurrentAgencyId UUID agencyId, @Valid @RequestBody AgencyRequest request) {
        return agencyService.update(agencyId, request);
    }
}