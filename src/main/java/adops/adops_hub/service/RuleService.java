package adops.adops_hub.service;

import adops.adops_hub.dto.PageResponse;
import adops.adops_hub.dto.RuleCreateRequest;
import adops.adops_hub.dto.RuleResponse;
import adops.adops_hub.dto.RuleUpdateRequest;
import adops.adops_hub.enums.RuleMode;
import org.springframework.data.domain.Pageable;

import java.util.UUID;

public interface RuleService {

    RuleResponse create(UUID agencyId, RuleCreateRequest request);

    PageResponse<RuleResponse> findAll(UUID agencyId, UUID clientId, RuleMode mode, Pageable pageable);

    RuleResponse findById(UUID agencyId, UUID id);

    RuleResponse update(UUID agencyId, UUID id, RuleUpdateRequest request);

    RuleResponse changeMode(UUID agencyId, UUID id, RuleMode mode);

    RuleResponse setEnabled(UUID agencyId, UUID id, boolean enabled);
}