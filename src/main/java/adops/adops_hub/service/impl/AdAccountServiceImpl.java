package adops.adops_hub.service.impl;

import adops.adops_hub.dto.AdAccountCreateRequest;
import adops.adops_hub.dto.AdAccountResponse;
import adops.adops_hub.dto.PageResponse;
import adops.adops_hub.enums.ConnectionStatus;
import adops.adops_hub.enums.Platform;
import adops.adops_hub.exception.ConflictException;
import adops.adops_hub.exception.InvalidFieldException;
import adops.adops_hub.exception.ResourceNotFoundException;
import adops.adops_hub.integration.AccountInfo;
import adops.adops_hub.integration.AdPlatformRegistry;
import adops.adops_hub.integration.PlatformException;
import adops.adops_hub.mapper.AdAccountMapper;
import adops.adops_hub.model.AdAccount;
import adops.adops_hub.model.Client;
import adops.adops_hub.repository.AdAccountRepository;
import adops.adops_hub.repository.ClientRepository;
import adops.adops_hub.service.AdAccountService;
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
public class AdAccountServiceImpl implements AdAccountService {

    private final AdAccountRepository repository;
    private final ClientRepository clientRepository;
    private final AdPlatformRegistry registry;
    private final AdAccountMapper mapper;

    // Not @Transactional on purpose: the call to the platform must not hold a database transaction open.
    @Override
    public AdAccountResponse connect(UUID agencyId, AdAccountCreateRequest request) {
        Client client = clientRepository.findByIdAndAgencyId(request.clientId(), agencyId)
                .orElseThrow(() -> new ResourceNotFoundException("Client", request.clientId()));

        Platform platform = request.platform();
        String externalId = request.externalAccountId();

        if (!platform.accepts(externalId)) {
            throw new InvalidFieldException("externalAccountId",
                    "Invalid account id for %s. Expected: %s".formatted(platform, platform.externalIdFormat()));
        }
        if (repository.existsByAgencyIdAndPlatformAndExternalAccountId(agencyId, platform, externalId)) {
            throw new ConflictException("This ad account is already connected in your agency");
        }

        AccountInfo info = registry.forPlatform(platform).fetchAccount(externalId);

        String clientCurrency = client.getCurrency().getCurrencyCode();
        if (!clientCurrency.equals(info.currencyCode())) {
            throw new ConflictException(
                    "The account currency (%s) differs from the client currency (%s)"
                            .formatted(info.currencyCode(), clientCurrency));
        }

        AdAccount account = new AdAccount();
        account.setAgencyId(agencyId);
        account.setClientId(client.getId());
        account.setPlatform(platform);
        account.setExternalAccountId(externalId);
        account.setDisplayName(info.name());
        account.setConnectionStatus(ConnectionStatus.CONNECTED);

        AdAccount saved = repository.saveAndFlush(account);
        log.info("Ad account connected: id={}, agencyId={}, platform={}", saved.getId(), agencyId, platform);
        return mapper.toResponse(saved);
    }

    @Override
    @Transactional(readOnly = true)
    public PageResponse<AdAccountResponse> findAll(UUID agencyId, UUID clientId, Platform platform, Pageable pageable) {
        Page<AdAccount> page;
        if (clientId != null && platform != null) {
            page = repository.findAllByAgencyIdAndClientIdAndPlatform(agencyId, clientId, platform, pageable);
        } else if (clientId != null) {
            page = repository.findAllByAgencyIdAndClientId(agencyId, clientId, pageable);
        } else if (platform != null) {
            page = repository.findAllByAgencyIdAndPlatform(agencyId, platform, pageable);
        } else {
            page = repository.findAllByAgencyId(agencyId, pageable);
        }
        return PageResponse.from(page.map(mapper::toResponse));
    }

    @Override
    @Transactional(readOnly = true)
    public AdAccountResponse findById(UUID agencyId, UUID id) {
        return mapper.toResponse(getOwned(agencyId, id));
    }

    // Not @Transactional: see connect. We also catch the platform errors instead of letting them
    // propagate, because an exception leaving a transactional method would roll the new status back.
    @Override
    public AdAccountResponse checkConnection(UUID agencyId, UUID id) {
        AdAccount account = getOwned(agencyId, id);
        try {
            AccountInfo info = registry.forPlatform(account.getPlatform())
                    .fetchAccount(account.getExternalAccountId());
            account.setDisplayName(info.name());
            account.setConnectionStatus(ConnectionStatus.CONNECTED);
        } catch (PlatformException e) {
            switch (e.getReason()) {
                case ACCOUNT_NOT_FOUND -> account.setConnectionStatus(ConnectionStatus.ERROR);
                case AUTHORIZATION_EXPIRED -> account.setConnectionStatus(ConnectionStatus.EXPIRED);
                case UNAVAILABLE -> throw e; // temporary failure: keep the last known status
            }
        }
        AdAccount saved = repository.saveAndFlush(account);
        log.info("Ad account checked: id={}, status={}", saved.getId(), saved.getConnectionStatus());
        return mapper.toResponse(saved);
    }

    @Override
    @Transactional
    public void disconnect(UUID agencyId, UUID id) {
        AdAccount account = getOwned(agencyId, id);
        repository.delete(account);
        log.info("Ad account disconnected: id={}, agencyId={}", id, agencyId);
    }

    private AdAccount getOwned(UUID agencyId, UUID id) {
        return repository.findByIdAndAgencyId(id, agencyId)
                .orElseThrow(() -> new ResourceNotFoundException("Ad account", id));
    }
}