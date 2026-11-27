package adops.adops_hub.repository;

import adops.adops_hub.enums.Role;
import adops.adops_hub.model.AppUser;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;
import java.util.UUID;

public interface AppUserRepository extends JpaRepository<AppUser, UUID> {

    Optional<AppUser> findByIdAndAgencyId(UUID id, UUID agencyId);

    Page<AppUser> findAllByAgencyId(UUID agencyId, Pageable pageable);

    Page<AppUser> findByAgencyIdAndNameContainingIgnoreCase(UUID agencyId, String name, Pageable pageable);

    Optional<AppUser> findByEmailIgnoreCase(String email);

    boolean existsByEmailIgnoreCase(String email);

    long countByAgencyIdAndRoleAndActiveTrue(UUID agencyId, Role role);
}