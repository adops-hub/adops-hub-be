package adops.adops_hub.service.impl;

import adops.adops_hub.dto.AdminRequest;
import adops.adops_hub.dto.AgencyRegistrationRequest;
import adops.adops_hub.dto.AgencyRegistrationResponse;
import adops.adops_hub.dto.AgencyRequest;
import adops.adops_hub.dto.AgencyResponse;
import adops.adops_hub.dto.PageResponse;
import adops.adops_hub.dto.UserCreateRequest;
import adops.adops_hub.dto.UserResponse;
import adops.adops_hub.enums.Role;
import adops.adops_hub.exception.ConflictException;
import adops.adops_hub.exception.ResourceNotFoundException;
import adops.adops_hub.mapper.AgencyMapper;
import adops.adops_hub.model.Agency;
import adops.adops_hub.repository.AgencyRepository;
import adops.adops_hub.service.AgencyService;
import adops.adops_hub.service.UserService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@Slf4j
@Service
@RequiredArgsConstructor
public class AgencyServiceImpl implements AgencyService {

    private final AgencyRepository agencyRepository;
    private final AgencyMapper agencyMapper;
    private final UserService userService;

    @Override
    @Transactional
    public AgencyRegistrationResponse register(AgencyRegistrationRequest request) {
        AgencyRequest agencyData = request.agency();
        if (agencyRepository.existsByNameIgnoreCase(agencyData.name())) {
            throw new ConflictException("An agency named '%s' already exists".formatted(agencyData.name()));
        }
        Agency saved = agencyRepository.saveAndFlush(agencyMapper.toEntity(agencyData));

        AdminRequest admin = request.admin();
        UserResponse adminResponse = userService.create(
                saved.getId(),
                new UserCreateRequest(admin.name(), admin.email(), admin.password(), Role.ADMIN));

        log.info("Agency registered: id={}", saved.getId());
        return new AgencyRegistrationResponse(agencyMapper.toResponse(saved), adminResponse);
    }

    @Override
    @Transactional(readOnly = true)
    public AgencyResponse findById(UUID id) {
        return agencyMapper.toResponse(getAgencyOrThrow(id));
    }

    @Override
    @Transactional(readOnly = true)
    public PageResponse<AgencyResponse> findAll(String name, Pageable pageable) {
        Page<Agency> page = (name == null || name.isBlank())
                ? agencyRepository.findAll(pageable)
                : agencyRepository.findByNameContainingIgnoreCase(name.strip(), pageable);
        return PageResponse.from(page.map(agencyMapper::toResponse));
    }

    @Override
    @Transactional
    public AgencyResponse update(UUID id, AgencyRequest request) {
        Agency agency = getAgencyOrThrow(id);
        if (agencyRepository.existsByNameIgnoreCaseAndIdNot(request.name(), id)) {
            throw new ConflictException("An agency named '%s' already exists".formatted(request.name()));
        }
        agencyMapper.updateEntity(request, agency);
        Agency saved = agencyRepository.saveAndFlush(agency);
        log.info("Agency updated: id={}", saved.getId());
        return agencyMapper.toResponse(saved);
    }

    @Override
    @Transactional
    public void delete(UUID id) {
        if (!agencyRepository.existsById(id)) {
            throw new ResourceNotFoundException("Agency", id);
        }
        agencyRepository.deleteById(id);
        log.info("Agency deleted: id={}", id);
    }

    private Agency getAgencyOrThrow(UUID id) {
        return agencyRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Agency", id));
    }
}