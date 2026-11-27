package adops.adops_hub.service;

import adops.adops_hub.dto.AgencyRequest;
import adops.adops_hub.dto.AgencyResponse;
import adops.adops_hub.dto.PageResponse;
import org.springframework.data.domain.Pageable;

import java.util.UUID;

public interface AgencyService {

    AgencyResponse create(AgencyRequest request);

    AgencyResponse findById(UUID id);

    PageResponse<AgencyResponse> findAll(String name, Pageable pageable);

    AgencyResponse update(UUID id, AgencyRequest request);

    void delete(UUID id);
}