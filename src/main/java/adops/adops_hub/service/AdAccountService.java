package adops.adops_hub.service;

import adops.adops_hub.dto.AdAccountCreateRequest;
import adops.adops_hub.dto.AdAccountResponse;
import adops.adops_hub.dto.PageResponse;
import adops.adops_hub.enums.Platform;
import org.springframework.data.domain.Pageable;

import java.util.UUID;

public interface AdAccountService {

    AdAccountResponse connect(UUID agencyId, AdAccountCreateRequest request);

    PageResponse<AdAccountResponse> findAll(UUID agencyId, UUID clientId, Platform platform, Pageable pageable);

    AdAccountResponse findById(UUID agencyId, UUID id);

    AdAccountResponse checkConnection(UUID agencyId, UUID id);

    void disconnect(UUID agencyId, UUID id);
}