package adops.adops_hub.repository;

import adops.adops_hub.model.Client;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;
import java.util.UUID;

public interface ClientRepository extends JpaRepository<Client, UUID> {

    Optional<Client> findByIdAndAgencyId(UUID id, UUID agencyId);

    Page<Client> findAllByAgencyId(UUID agencyId, Pageable pageable);

    Page<Client> findByAgencyIdAndNameContainingIgnoreCase(UUID agencyId, String name, Pageable pageable);

    boolean existsByAgencyIdAndNameIgnoreCase(UUID agencyId, String name);

    boolean existsByAgencyIdAndNameIgnoreCaseAndIdNot(UUID agencyId, String name, UUID id);
}