package adops.adops_hub.service.impl;

import adops.adops_hub.dto.ClientRequest;
import adops.adops_hub.dto.ClientResponse;
import adops.adops_hub.dto.PageResponse;
import adops.adops_hub.exception.ConflictException;
import adops.adops_hub.exception.ResourceNotFoundException;
import adops.adops_hub.mapper.ClientMapper;
import adops.adops_hub.model.Client;
import adops.adops_hub.repository.AgencyRepository;
import adops.adops_hub.repository.ClientRepository;
import adops.adops_hub.service.ClientService;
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
public class ClientServiceImpl implements ClientService {

    private final ClientRepository clientRepository;
    private final AgencyRepository agencyRepository;
    private final ClientMapper clientMapper;

    @Override
    @Transactional
    public ClientResponse create(UUID agencyId, ClientRequest request) {
        requireAgency(agencyId);

        if (clientRepository.existsByAgencyIdAndNameIgnoreCase(agencyId, request.name())) {
            throw new ConflictException(nameTakenMessage(request.name()));
        }

        Client client = clientMapper.toEntity(request);
        client.setAgencyId(agencyId);

        Client saved = clientRepository.saveAndFlush(client);

        log.info("Client created: id={}, agencyId={}", saved.getId(), agencyId);

        return clientMapper.toResponse(saved);
    }

    @Override
    @Transactional(readOnly = true)
    public ClientResponse findById(UUID agencyId, UUID clientId) {
        return clientMapper.toResponse(getClientOrThrow(agencyId, clientId));
    }

    @Override
    @Transactional(readOnly = true)
    public PageResponse<ClientResponse> findAll(UUID agencyId, String name, Pageable pageable) {
        requireAgency(agencyId);

        Page<Client> page = (name == null || name.isBlank())
                ? clientRepository.findAllByAgencyId(agencyId, pageable)
                : clientRepository.findByAgencyIdAndNameContainingIgnoreCase(agencyId, name.strip(), pageable);

        return PageResponse.from(page.map(clientMapper::toResponse));
    }

    @Override
    @Transactional
    public ClientResponse update(UUID agencyId, UUID clientId, ClientRequest request) {
        Client client = getClientOrThrow(agencyId, clientId);

        if (clientRepository.existsByAgencyIdAndNameIgnoreCaseAndIdNot(agencyId, request.name(), clientId)) {
            throw new ConflictException(nameTakenMessage(request.name()));
        }

        clientMapper.updateEntity(request, client);

        Client saved = clientRepository.saveAndFlush(client);

        log.info("Client updated: id={}, agencyId={}", saved.getId(), agencyId);

        return clientMapper.toResponse(saved);
    }

    @Override
    @Transactional
    public void delete(UUID agencyId, UUID clientId) {
        clientRepository.delete(getClientOrThrow(agencyId, clientId));

        log.info("Client deleted: id={}, agencyId={}", clientId, agencyId);
    }

    private Client getClientOrThrow(UUID agencyId, UUID clientId) {
        return clientRepository.findByIdAndAgencyId(clientId, agencyId)
                .orElseThrow(() -> new ResourceNotFoundException("Client", clientId));
    }

    private void requireAgency(UUID agencyId) {
        if (!agencyRepository.existsById(agencyId)) {
            throw new ResourceNotFoundException("Agency", agencyId);
        }
    }

    private String nameTakenMessage(String name) {
        return "A client named '%s' already exists in this agency".formatted(name);
    }
}
