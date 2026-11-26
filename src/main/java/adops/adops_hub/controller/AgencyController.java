package adops.adops_hub.controller;

import adops.adops_hub.dto.AgencyRequest;
import adops.adops_hub.dto.AgencyResponse;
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
import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.util.UUID;

@RestController
@RequestMapping("/api/v1/agencies")
@RequiredArgsConstructor
@Tag(name = "Agencies", description = "Register and manage the agencies (tenants) that use AdOps Hub")
public class AgencyController {

    private final AgencyService agencyService;

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @Operation(
            summary = "Create an agency",
            description = "Creates an agency, the root tenant of the system. Leading and trailing spaces in the name are removed.")
    @ApiResponses({
            @ApiResponse(responseCode = "201", description = "Agency created"),
            @ApiResponse(responseCode = "400", description = "Invalid payload",
                    content = @Content(schema = @Schema(implementation = ProblemDetail.class)))
    })
    public AgencyResponse create(@Valid @RequestBody AgencyRequest request) {
        return agencyService.create(request);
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
            description = "Replaces all the data of the agency. Optional fields that are omitted are cleared.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Agency updated"),
            @ApiResponse(responseCode = "400", description = "Invalid payload",
                    content = @Content(schema = @Schema(implementation = ProblemDetail.class))),
            @ApiResponse(responseCode = "404", description = "Agency not found",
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