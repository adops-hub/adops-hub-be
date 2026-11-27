package adops.adops_hub.service.impl;

import adops.adops_hub.dto.PageResponse;
import adops.adops_hub.dto.UserCreateRequest;
import adops.adops_hub.dto.UserResponse;
import adops.adops_hub.dto.UserUpdateRequest;
import adops.adops_hub.enums.Role;
import adops.adops_hub.exception.ConflictException;
import adops.adops_hub.exception.ResourceNotFoundException;
import adops.adops_hub.mapper.UserMapper;
import adops.adops_hub.model.AppUser;
import adops.adops_hub.repository.AgencyRepository;
import adops.adops_hub.repository.AppUserRepository;
import adops.adops_hub.service.UserService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@Slf4j
@Service
@RequiredArgsConstructor
public class UserServiceImpl implements UserService {

    private final AppUserRepository userRepository;
    private final AgencyRepository agencyRepository;
    private final UserMapper userMapper;
    private final PasswordEncoder passwordEncoder;

    @Override
    @Transactional
    public UserResponse create(UUID agencyId, UserCreateRequest request) {
        requireAgency(agencyId);

        if (userRepository.existsByEmailIgnoreCase(request.email())) {
            throw new ConflictException("A user with this e-mail already exists");
        }

        AppUser user = userMapper.toEntity(request);
        user.setAgencyId(agencyId);
        user.setPasswordHash(passwordEncoder.encode(request.password()));

        AppUser saved = userRepository.saveAndFlush(user);

        log.info("User created: id={}, agencyId={}, role={}", saved.getId(), agencyId, saved.getRole());

        return userMapper.toResponse(saved);
    }

    @Override
    @Transactional(readOnly = true)
    public UserResponse findById(UUID agencyId, UUID userId) {
        return userMapper.toResponse(getUserOrThrow(agencyId, userId));
    }

    @Override
    @Transactional(readOnly = true)
    public PageResponse<UserResponse> findAll(UUID agencyId, String name, Pageable pageable) {
        requireAgency(agencyId);
        Page<AppUser> page = (name == null || name.isBlank())
                ? userRepository.findAllByAgencyId(agencyId, pageable)
                : userRepository.findByAgencyIdAndNameContainingIgnoreCase(agencyId, name.strip(), pageable);
        return PageResponse.from(page.map(userMapper::toResponse));
    }

    @Override
    @Transactional
    public UserResponse update(UUID agencyId, UUID userId, UserUpdateRequest request) {
        AppUser user = getUserOrThrow(agencyId, userId);
        ensureAgencyKeepsAnAdmin(user, request);
        userMapper.updateEntity(request, user);
        AppUser saved = userRepository.saveAndFlush(user);
        log.info("User updated: id={}, agencyId={}, role={}, active={}",
                saved.getId(), agencyId, saved.getRole(), saved.isActive());
        return userMapper.toResponse(saved);
    }

    private void ensureAgencyKeepsAnAdmin(AppUser user, UserUpdateRequest request) {
        boolean isActiveAdmin = user.isActive() && user.getRole() == Role.ADMIN;
        boolean staysActiveAdmin = request.active() && request.role() == Role.ADMIN;

        if (isActiveAdmin
                && !staysActiveAdmin
                && userRepository.countByAgencyIdAndRoleAndActiveTrue(user.getAgencyId(), Role.ADMIN) <= 1) {
            throw new ConflictException("An agency must keep at least one active administrator");
        }
    }

    private AppUser getUserOrThrow(UUID agencyId, UUID userId) {
        return userRepository.findByIdAndAgencyId(userId, agencyId)
                .orElseThrow(() -> new ResourceNotFoundException("User", userId));
    }

    private void requireAgency(UUID agencyId) {
        if (!agencyRepository.existsById(agencyId)) {
            throw new ResourceNotFoundException("Agency", agencyId);
        }
    }
}
