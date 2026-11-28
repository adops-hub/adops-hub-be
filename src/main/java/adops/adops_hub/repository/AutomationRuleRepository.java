package adops.adops_hub.repository;

import adops.adops_hub.enums.RuleMode;
import adops.adops_hub.model.AutomationRule;
import jakarta.persistence.LockModeType;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Optional;
import java.util.UUID;

public interface AutomationRuleRepository extends JpaRepository<AutomationRule, UUID> {

    Optional<AutomationRule> findByIdAndAgencyId(UUID id, UUID agencyId);

    Page<AutomationRule> findAllByAgencyId(UUID agencyId, Pageable pageable);

    Page<AutomationRule> findAllByAgencyIdAndClientId(UUID agencyId, UUID clientId, Pageable pageable);

    Page<AutomationRule> findAllByAgencyIdAndMode(UUID agencyId, RuleMode mode, Pageable pageable);

    Page<AutomationRule> findAllByAgencyIdAndClientIdAndMode(
            UUID agencyId, UUID clientId, RuleMode mode, Pageable pageable);

    boolean existsByAgencyIdAndClientIdAndNameIgnoreCase(UUID agencyId, UUID clientId, String name);

    boolean existsByAgencyIdAndClientIdAndNameIgnoreCaseAndIdNot(
            UUID agencyId, UUID clientId, String name, UUID id);

    /** Locks the row until the transaction ends, so a simulation and an edit cannot overwrite each other. */
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select r from AutomationRule r where r.id = :id and r.agencyId = :agencyId")
    Optional<AutomationRule> findByIdAndAgencyIdForUpdate(@Param("id") UUID id, @Param("agencyId") UUID agencyId);
}