package adops.adops_hub.service.impl;

import adops.adops_hub.dto.AgencyRequest;
import adops.adops_hub.dto.AgencyResponse;
import adops.adops_hub.exception.ResourceNotFoundException;
import adops.adops_hub.mapper.AgencyMapper;
import adops.adops_hub.model.Agency;
import adops.adops_hub.repository.AgencyRepository;
import adops.adops_hub.service.AgencyService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@Slf4j
@Service
@RequiredArgsConstructor
public class AgencyServiceImpl implements AgencyService {

    private final AgencyRepository agencyRepository;
    private final AgencyMapper agencyMapper;

    @Override
    @Transactional
    public AgencyResponse create(AgencyRequest request) {
        Agency saved = agencyRepository.saveAndFlush(agencyMapper.toEntity(request));
        log.info("Agency created: id={}", saved.getId());
        return agencyMapper.toResponse(saved);
    }

    @Override
    @Transactional(readOnly = true)
    public AgencyResponse findById(UUID id) {
        return agencyMapper.toResponse(getAgencyOrThrow(id));
    }

    @Override
    @Transactional
    public AgencyResponse update(UUID id, AgencyRequest request) {
        Agency agency = getAgencyOrThrow(id);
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