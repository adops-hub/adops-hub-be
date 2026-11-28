package adops.adops_hub.repository;

import adops.adops_hub.enums.Platform;
import adops.adops_hub.model.AdAccount;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface AdAccountRepository extends JpaRepository<AdAccount, UUID> {

    Optional<AdAccount> findByIdAndAgencyId(UUID id, UUID agencyId);

    Page<AdAccount> findAllByAgencyId(UUID agencyId, Pageable pageable);

    Page<AdAccount> findAllByAgencyIdAndClientId(UUID agencyId, UUID clientId, Pageable pageable);

    Page<AdAccount> findAllByAgencyIdAndPlatform(UUID agencyId, Platform platform, Pageable pageable);

    Page<AdAccount> findAllByAgencyIdAndClientIdAndPlatform(
            UUID agencyId, UUID clientId, Platform platform, Pageable pageable);

    boolean existsByAgencyIdAndPlatformAndExternalAccountId(UUID agencyId, Platform platform, String externalAccountId);

    @Query("select a.id from AdAccount a where a.agencyId = :agencyId and a.clientId = :clientId")
    List<UUID> findIdsByAgencyIdAndClientId(@Param("agencyId") UUID agencyId, @Param("clientId") UUID clientId);
}