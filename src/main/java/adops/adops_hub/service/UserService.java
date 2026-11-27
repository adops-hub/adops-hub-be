package adops.adops_hub.service;

import adops.adops_hub.dto.PageResponse;
import adops.adops_hub.dto.UserCreateRequest;
import adops.adops_hub.dto.UserResponse;
import adops.adops_hub.dto.UserUpdateRequest;
import org.springframework.data.domain.Pageable;

import java.util.UUID;

public interface UserService {

    UserResponse create(UUID agencyId, UserCreateRequest request);

    UserResponse findById(UUID agencyId, UUID userId);

    PageResponse<UserResponse> findAll(UUID agencyId, String name, Pageable pageable);

    UserResponse update(UUID agencyId, UUID userId, UserUpdateRequest request);
}