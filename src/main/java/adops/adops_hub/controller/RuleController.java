package adops.adops_hub.controller;

import adops.adops_hub.config.CommonErrorResponses;
import adops.adops_hub.config.CurrentAgencyId;
import adops.adops_hub.config.OpenApiConfig;
import adops.adops_hub.config.SecuredErrorResponses;
import adops.adops_hub.dto.*;
import adops.adops_hub.enums.RuleMode;
import adops.adops_hub.service.RuleService;
import adops.adops_hub.service.RuleSimulationService;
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
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.util.UUID;

@RestController
@RequestMapping("/api/v1/rules")
@RequiredArgsConstructor
@Tag(name = "Rules", description = "Automation rules. Every rule starts in simulation (DRY_RUN) and must be "
        + "simulated before it can go live. Any signed-in user can read; creating and changing needs ADMIN or MANAGER.")
@SecurityRequirement(name = OpenApiConfig.BEARER_AUTH)
@CommonErrorResponses
@SecuredErrorResponses
public class RuleController {

    private final RuleService ruleService;
    private final RuleSimulationService simulationService;

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @PreAuthorize("hasAnyRole('ADMIN', 'MANAGER')")
    @Operation(summary = "Create a rule", description = "Requires role ADMIN or MANAGER. The rule starts in DRY_RUN and enabled.")
    @ApiResponses({
            @ApiResponse(responseCode = "201", description = "Rule created"),
            @ApiResponse(responseCode = "404", description = "Client not found"),
            @ApiResponse(responseCode = "409", description = "A rule with this name already exists for the client")
    })
    public RuleResponse create(@CurrentAgencyId UUID agencyId, @Valid @RequestBody RuleCreateRequest request) {
        return ruleService.create(agencyId, request);
    }

    @GetMapping
    @ResponseStatus(HttpStatus.OK)
    @Operation(summary = "List rules", description = "Optional filters: client and mode.")
    public PageResponse<RuleResponse> list(
            @CurrentAgencyId UUID agencyId,
            @Parameter(description = "Only rules of this client") @RequestParam(required = false) UUID clientId,
            @Parameter(description = "Only rules in this mode") @RequestParam(required = false) RuleMode mode,
            @ParameterObject @PageableDefault(sort = "createdAt", direction = Sort.Direction.DESC) Pageable pageable) {
        return ruleService.findAll(agencyId, clientId, mode, pageable);
    }

    @GetMapping("/{id}")
    @ResponseStatus(HttpStatus.OK)
    @Operation(summary = "Get a rule")
    @ApiResponses(@ApiResponse(responseCode = "404", description = "Rule not found"))
    public RuleResponse get(@CurrentAgencyId UUID agencyId, @PathVariable UUID id) {
        return ruleService.findById(agencyId, id);
    }

    @PutMapping("/{id}")
    @ResponseStatus(HttpStatus.OK)
    @PreAuthorize("hasAnyRole('ADMIN', 'MANAGER')")
    @Operation(summary = "Edit a rule",
            description = "Requires role ADMIN or MANAGER. Replaces the definition. The rule goes back to DRY_RUN and "
                    + "its simulation is discarded, because an edited rule is a different rule.")
    @ApiResponses({
            @ApiResponse(responseCode = "404", description = "Rule not found"),
            @ApiResponse(responseCode = "409", description = "A rule with this name already exists for the client")
    })
    public RuleResponse update(@CurrentAgencyId UUID agencyId, @PathVariable UUID id,
                               @Valid @RequestBody RuleUpdateRequest request) {
        return ruleService.update(agencyId, id, request);
    }

    @PutMapping("/{id}/mode")
    @ResponseStatus(HttpStatus.OK)
    @PreAuthorize("hasAnyRole('ADMIN', 'MANAGER')")
    @Operation(summary = "Change the mode",
            description = "Requires role ADMIN or MANAGER. Going back to DRY_RUN is always allowed. Leaving it requires "
                    + "a recorded simulation of the current definition (409 otherwise). A rule whose action is ALERT "
                    + "cannot require approval (400).")
    @ApiResponses({
            @ApiResponse(responseCode = "404", description = "Rule not found"),
            @ApiResponse(responseCode = "409", description = "The rule was not simulated yet")
    })
    public RuleResponse changeMode(@CurrentAgencyId UUID agencyId, @PathVariable UUID id,
                                   @Valid @RequestBody RuleModeRequest request) {
        return ruleService.changeMode(agencyId, id, request.mode());
    }

    @PostMapping("/{id}/simulate")
    @ResponseStatus(HttpStatus.OK)
    @PreAuthorize("hasAnyRole('ADMIN', 'MANAGER')")
    @Operation(summary = "Simulate a rule",
            description = "Requires role ADMIN or MANAGER. Replays the rule over the last N days using the stored "
                    + "metrics and reports when it would have fired. Changes nothing in the ad accounts. It records "
                    + "that the current definition was simulated, which allows taking the rule live. "
                    + "Returns 409 (and records nothing) when there are no metrics in the period.")
    @ApiResponses({
            @ApiResponse(responseCode = "404", description = "Rule not found"),
            @ApiResponse(responseCode = "409", description = "No metrics in the period; sync first")
    })
    public SimulationResponse simulate(
            @CurrentAgencyId UUID agencyId, @PathVariable UUID id,
            @Parameter(description = "Days to simulate over, today included (1 to 30, default 14)")
            @RequestParam(required = false) Integer days) {
        return simulationService.simulate(agencyId, id, days);
    }

    @PostMapping("/{id}/enable")
    @ResponseStatus(HttpStatus.OK)
    @PreAuthorize("hasAnyRole('ADMIN', 'MANAGER')")
    @Operation(summary = "Enable a rule", description = "Requires role ADMIN or MANAGER. Idempotent.")
    @ApiResponses(@ApiResponse(responseCode = "404", description = "Rule not found"))
    public RuleResponse enable(@CurrentAgencyId UUID agencyId, @PathVariable UUID id) {
        return ruleService.setEnabled(agencyId, id, true);
    }

    @PostMapping("/{id}/disable")
    @ResponseStatus(HttpStatus.OK)
    @PreAuthorize("hasAnyRole('ADMIN', 'MANAGER')")
    @Operation(summary = "Disable a rule", description = "Requires role ADMIN or MANAGER. A disabled rule is never "
            + "evaluated. Idempotent. Rules are disabled, not deleted, because later records will refer to them.")
    @ApiResponses(@ApiResponse(responseCode = "404", description = "Rule not found"))
    public RuleResponse disable(@CurrentAgencyId UUID agencyId, @PathVariable UUID id) {
        return ruleService.setEnabled(agencyId, id, false);
    }
}