package adops.adops_hub.controller;

import adops.adops_hub.config.CommonErrorResponses;
import adops.adops_hub.config.CurrentAgencyId;
import adops.adops_hub.config.OpenApiConfig;
import adops.adops_hub.config.SecuredErrorResponses;
import adops.adops_hub.dto.ClientRequest;
import adops.adops_hub.dto.ClientResponse;
import adops.adops_hub.dto.PageResponse;
import adops.adops_hub.service.ClientService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springdoc.core.annotations.ParameterObject;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.SortDefault;
import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.DeleteMapping;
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
@RequestMapping("/api/v1/clients")
@SecurityRequirement(name = OpenApiConfig.BEARER_AUTH)
@SecuredErrorResponses
@RequiredArgsConstructor
@Tag(name = "Clients", description = "Manage the clients of an agency: the advertisers whose ad accounts the agency operates")
@CommonErrorResponses
public class ClientController {

    private final ClientService clientService;

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @PreAuthorize("hasAnyRole('ADMIN', 'MANAGER')")
    @Operation(
            summary = "Create a client",
            description = "Creates a client for the given agency. The name must be unique within the agency, ignoring case. "
                    + "Currency is an ISO 4217 code (e.g. BRL) and timezone an IANA zone id (e.g. America/Sao_Paulo).")
    @ApiResponses({
            @ApiResponse(responseCode = "201", description = "Client created"),
            @ApiResponse(responseCode = "404", description = "Agency not found",
                    content = @Content(schema = @Schema(implementation = ProblemDetail.class))),
            @ApiResponse(responseCode = "409", description = "The agency already has a client with this name",
                    content = @Content(schema = @Schema(implementation = ProblemDetail.class)))
    })
    public ClientResponse create(
            @Parameter(description = "Agency identifier", example = "cfbf7095-6ec9-40da-9fac-8570b746de4d")
            @CurrentAgencyId UUID agencyId,
            @Valid @RequestBody ClientRequest request) {
        return clientService.create(agencyId, request);
    }

    @GetMapping
    @ResponseStatus(HttpStatus.OK)
    @Operation(
            summary = "List clients of an agency",
            description = "Returns a page of the agency's clients. Use page (zero-based), size (max 100) and sort "
                    + "(name, createdAt or updatedAt, e.g. sort=name,asc). Without sort, clients are ordered by name. "
                    + "The optional name filter matches part of the name, ignoring case. "
                    + "An empty result returns an empty data array.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Page of clients"),
            @ApiResponse(responseCode = "404", description = "Agency not found",
                    content = @Content(schema = @Schema(implementation = ProblemDetail.class)))
    })
    public PageResponse<ClientResponse> findAll(
            @Parameter(description = "Agency identifier", example = "cfbf7095-6ec9-40da-9fac-8570b746de4d")
            @CurrentAgencyId UUID agencyId,
            @Parameter(description = "Part of the client name to search for, ignoring case", example = "sorriso")
            @RequestParam(required = false) String name,
            @ParameterObject @SortDefault(sort = "name", direction = Sort.Direction.ASC) Pageable pageable) {
        return clientService.findAll(agencyId, name, pageable);
    }

    @GetMapping("/{clientId}")
    @ResponseStatus(HttpStatus.OK)
    @Operation(
            summary = "Get a client",
            description = "Returns the client, only if it belongs to the given agency.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Client found"),
            @ApiResponse(responseCode = "404", description = "Client not found in this agency",
                    content = @Content(schema = @Schema(implementation = ProblemDetail.class)))
    })
    public ClientResponse findById(
            @Parameter(description = "Agency identifier", example = "cfbf7095-6ec9-40da-9fac-8570b746de4d")
            @CurrentAgencyId UUID agencyId,
            @Parameter(description = "Client identifier", example = "8a1f3c52-5d0e-4b7a-9c61-2f4e7d9b0a13")
            @PathVariable UUID clientId) {
        return clientService.findById(agencyId, clientId);
    }

    @PutMapping("/{clientId}")
    @ResponseStatus(HttpStatus.OK)
    @PreAuthorize("hasAnyRole('ADMIN', 'MANAGER')")
    @Operation(
            summary = "Update a client",
            description = "Replaces all the data of the client. The name must stay unique within the agency, ignoring case. "
                    + "A client never changes agency.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Client updated"),
            @ApiResponse(responseCode = "404", description = "Client not found in this agency",
                    content = @Content(schema = @Schema(implementation = ProblemDetail.class))),
            @ApiResponse(responseCode = "409", description = "Another client of the agency already uses this name",
                    content = @Content(schema = @Schema(implementation = ProblemDetail.class)))
    })
    public ClientResponse update(
            @Parameter(description = "Agency identifier", example = "cfbf7095-6ec9-40da-9fac-8570b746de4d")
            @CurrentAgencyId UUID agencyId,
            @Parameter(description = "Client identifier", example = "8a1f3c52-5d0e-4b7a-9c61-2f4e7d9b0a13")
            @PathVariable UUID clientId,
            @Valid @RequestBody ClientRequest request) {
        return clientService.update(agencyId, clientId, request);
    }

    @DeleteMapping("/{clientId}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @PreAuthorize("hasAnyRole('ADMIN', 'MANAGER')")
    @Operation(
            summary = "Delete a client",
            description = "Permanently deletes the client. This cannot be undone.")
    @ApiResponses({
            @ApiResponse(responseCode = "204", description = "Client deleted"),
            @ApiResponse(responseCode = "404", description = "Client not found in this agency",
                    content = @Content(schema = @Schema(implementation = ProblemDetail.class)))
    })
    public void delete(
            @Parameter(description = "Agency identifier", example = "cfbf7095-6ec9-40da-9fac-8570b746de4d")
            @CurrentAgencyId UUID agencyId,
            @Parameter(description = "Client identifier", example = "8a1f3c52-5d0e-4b7a-9c61-2f4e7d9b0a13")
            @PathVariable UUID clientId) {
        clientService.delete(agencyId, clientId);
    }
}