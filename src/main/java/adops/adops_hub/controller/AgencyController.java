package adops.adops_hub.controller;

import adops.adops_hub.config.CommonErrorResponses;
import adops.adops_hub.dto.*;
import adops.adops_hub.service.AgencyService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springdoc.core.annotations.ParameterObject;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.SortDefault;
import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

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

    @GetMapping
    @ResponseStatus(HttpStatus.OK)
    @Operation(
            summary = "List agencies",
            description = "Returns a page of agencies. Use page (zero-based), size (max 100) and sort "
                    + "(name, createdAt or updatedAt, e.g. sort=name,asc). Without sort, agencies are ordered by name. "
                    + "The optional name filter matches part of the name, ignoring case. "
                    + "An empty result returns an empty data array.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Page of agencies")
    })
    public PageResponse<AgencyResponse> findAll(
            @Parameter(description = "Part of the agency name to search for, ignoring case", example = "orbita")
            @RequestParam(required = false) String name,
            @ParameterObject @SortDefault(sort = "name", direction = Sort.Direction.ASC) Pageable pageable) {
        return agencyService.findAll(name, pageable);
    }

    @GetMapping("/{agencyId}")
    @ResponseStatus(HttpStatus.OK)
    @Operation(
            summary = "Get an agency",
            description = "Returns the agency with the given identifier.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Agency found"),
            @ApiResponse(responseCode = "404", description = "Agency not found",
                    content = @Content(schema = @Schema(implementation = ProblemDetail.class)))
    })
    public AgencyResponse findById(
            @Parameter(description = "Agency identifier", example = "cfbf7095-6ec9-40da-9fac-8570b746de4d")
            @PathVariable UUID agencyId) {
        return agencyService.findById(agencyId);
    }

    @PutMapping("/{agencyId}")
    @ResponseStatus(HttpStatus.OK)
    @Operation(
            summary = "Update an agency",
            description = "Replaces all the data of the agency. Optional fields that are omitted are cleared. "
                    + "The name must be unique among agencies, ignoring case.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Agency updated"),
            @ApiResponse(responseCode = "404", description = "Agency not found",
                    content = @Content(schema = @Schema(implementation = ProblemDetail.class))),
            @ApiResponse(responseCode = "409", description = "Another agency already uses this name",
                    content = @Content(schema = @Schema(implementation = ProblemDetail.class)))
    })
    public AgencyResponse update(
            @Parameter(description = "Agency identifier", example = "cfbf7095-6ec9-40da-9fac-8570b746de4d")
            @PathVariable UUID agencyId,
            @Valid @RequestBody AgencyRequest request) {
        return agencyService.update(agencyId, request);
    }

    @DeleteMapping("/{agencyId}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @Operation(
            summary = "Delete an agency",
            description = "Permanently deletes the agency. This cannot be undone.")
    @ApiResponses({
            @ApiResponse(responseCode = "204", description = "Agency deleted"),
            @ApiResponse(responseCode = "404", description = "Agency not found",
                    content = @Content(schema = @Schema(implementation = ProblemDetail.class)))
    })
    public void delete(
            @Parameter(description = "Agency identifier", example = "cfbf7095-6ec9-40da-9fac-8570b746de4d")
            @PathVariable UUID agencyId) {
        agencyService.delete(agencyId);
    }
}