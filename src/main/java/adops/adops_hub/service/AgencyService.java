package adops.adops_hub.service;

import adops.adops_hub.dto.AgencyRequest;
import adops.adops_hub.dto.AgencyResponse;

import java.util.UUID;

public interface AgencyService {

    AgencyResponse create(AgencyRequest request);

    AgencyResponse findById(UUID id);

    AgencyResponse update(UUID id, AgencyRequest request);

    void delete(UUID id);
}