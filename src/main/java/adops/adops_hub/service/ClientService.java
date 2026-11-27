package adops.adops_hub.service;

import adops.adops_hub.dto.ClientRequest;
import adops.adops_hub.dto.ClientResponse;
import adops.adops_hub.dto.PageResponse;
import org.springframework.data.domain.Pageable;

import java.util.UUID;

public interface ClientService {

    ClientResponse create(UUID agencyId, ClientRequest request);

    ClientResponse findById(UUID agencyId, UUID clientId);

    PageResponse<ClientResponse> findAll(UUID agencyId, String name, Pageable pageable);

    ClientResponse update(UUID agencyId, UUID clientId, ClientRequest request);

    void delete(UUID agencyId, UUID clientId);
}