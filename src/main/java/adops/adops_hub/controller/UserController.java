package adops.adops_hub.controller;

import adops.adops_hub.config.CommonErrorResponses;
import adops.adops_hub.config.CurrentAgencyId;
import adops.adops_hub.config.OpenApiConfig;
import adops.adops_hub.config.SecuredErrorResponses;
import adops.adops_hub.dto.PageResponse;
import adops.adops_hub.dto.UserCreateRequest;
import adops.adops_hub.dto.UserResponse;
import adops.adops_hub.dto.UserUpdateRequest;
import adops.adops_hub.service.UserService;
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
@RequestMapping("/api/v1/users")
@SecurityRequirement(name = OpenApiConfig.BEARER_AUTH)
@SecuredErrorResponses
@PreAuthorize("hasRole('ADMIN')")
@RequiredArgsConstructor
@Tag(name = "Users", description = "Manage the people who sign in to AdOps Hub on behalf of an agency")
@CommonErrorResponses
public class UserController {

    private final UserService userService;

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @Operation(
            summary = "Create a user",
            description = "Creates a user in the given agency. The e-mail is unique across the whole system and is stored in lower case. "
                    + "The password is stored only as a hash and is never returned.")
    @ApiResponses({
            @ApiResponse(responseCode = "201", description = "User created"),
            @ApiResponse(responseCode = "404", description = "Agency not found",
                    content = @Content(schema = @Schema(implementation = ProblemDetail.class))),
            @ApiResponse(responseCode = "409", description = "A user with this e-mail already exists",
                    content = @Content(schema = @Schema(implementation = ProblemDetail.class)))
    })
    public UserResponse create(
            @Parameter(description = "Agency identifier", example = "cfbf7095-6ec9-40da-9fac-8570b746de4d")
            @CurrentAgencyId UUID agencyId,
            @Valid @RequestBody UserCreateRequest request) {
        return userService.create(agencyId, request);
    }

    @GetMapping
    @ResponseStatus(HttpStatus.OK)
    @Operation(
            summary = "List users of an agency",
            description = "Returns a page of the agency's users. Use page (zero-based), size (max 100) and sort "
                    + "(name, email, role or createdAt, e.g. sort=name,asc). Without sort, users are ordered by name. "
                    + "The optional name filter matches part of the name, ignoring case. "
                    + "An empty result returns an empty data array.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Page of users"),
            @ApiResponse(responseCode = "404", description = "Agency not found",
                    content = @Content(schema = @Schema(implementation = ProblemDetail.class)))
    })
    public PageResponse<UserResponse> findAll(
            @Parameter(description = "Agency identifier", example = "cfbf7095-6ec9-40da-9fac-8570b746de4d")
            @CurrentAgencyId UUID agencyId,
            @Parameter(description = "Part of the user name to search for, ignoring case", example = "ana")
            @RequestParam(required = false) String name,
            @ParameterObject @SortDefault(sort = "name", direction = Sort.Direction.ASC) Pageable pageable) {
        return userService.findAll(agencyId, name, pageable);
    }

    @GetMapping("/{userId}")
    @ResponseStatus(HttpStatus.OK)
    @Operation(
            summary = "Get a user",
            description = "Returns the user, only if it belongs to the given agency.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "User found"),
            @ApiResponse(responseCode = "404", description = "User not found in this agency",
                    content = @Content(schema = @Schema(implementation = ProblemDetail.class)))
    })
    public UserResponse findById(
            @Parameter(description = "Agency identifier", example = "cfbf7095-6ec9-40da-9fac-8570b746de4d")
            @CurrentAgencyId UUID agencyId,
            @Parameter(description = "User identifier", example = "5e0f7c1a-3b2d-4c98-8f6e-1a2b3c4d5e6f")
            @PathVariable UUID userId) {
        return userService.findById(agencyId, userId);
    }

    @PutMapping("/{userId}")
    @ResponseStatus(HttpStatus.OK)
    @Operation(
            summary = "Update a user",
            description = "Replaces the name, role and active flag of the user. The e-mail and the password are not changed here. "
                    + "Users are never deleted, to keep the audit trail: set active to false instead. "
                    + "An agency must always keep at least one active administrator.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "User updated"),
            @ApiResponse(responseCode = "404", description = "User not found in this agency",
                    content = @Content(schema = @Schema(implementation = ProblemDetail.class))),
            @ApiResponse(responseCode = "409", description = "The change would leave the agency without an active administrator",
                    content = @Content(schema = @Schema(implementation = ProblemDetail.class)))
    })
    public UserResponse update(
            @Parameter(description = "Agency identifier", example = "cfbf7095-6ec9-40da-9fac-8570b746de4d")
            @CurrentAgencyId UUID agencyId,
            @Parameter(description = "User identifier", example = "5e0f7c1a-3b2d-4c98-8f6e-1a2b3c4d5e6f")
            @PathVariable UUID userId,
            @Valid @RequestBody UserUpdateRequest request) {
        return userService.update(agencyId, userId, request);
    }
}