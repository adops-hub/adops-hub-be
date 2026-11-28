package adops.adops_hub.controller;

import adops.adops_hub.config.CommonErrorResponses;
import adops.adops_hub.dto.*;
import adops.adops_hub.service.AgencyService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/agencies")
@RequiredArgsConstructor
@Tag(name = "Agencies", description = "Register and manage the agencies (tenants) that use AdOps Hub")
@CommonErrorResponses
public class AgencyController {

    private final AgencyService agencyService;

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @Operation(
            summary = "Register an agency",
            description = "Creates an agency, the root tenant of the system, together with its first administrator, "
                    + "in a single transaction: if any part fails, nothing is created. "
                    + "The agency name is unique among agencies and the administrator's e-mail is unique across the whole system, "
                    + "both ignoring case.")
    @ApiResponses({
            @ApiResponse(responseCode = "201", description = "Agency and administrator created"),
            @ApiResponse(responseCode = "409", description = "The agency name or the administrator's e-mail is already in use",
                    content = @Content(schema = @Schema(implementation = ProblemDetail.class)))
    })
    public AgencyRegistrationResponse create(@Valid @RequestBody AgencyRegistrationRequest request) {
        return agencyService.register(request);
    }
}