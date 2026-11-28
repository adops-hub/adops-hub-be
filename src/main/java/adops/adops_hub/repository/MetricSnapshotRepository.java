package adops.adops_hub.repository;

import adops.adops_hub.model.MetricSnapshot;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

public interface MetricSnapshotRepository extends JpaRepository<MetricSnapshot, UUID> {

    List<MetricSnapshot> findAllByAdAccountIdAndAgencyIdAndMetricDateBetween(
            UUID adAccountId, UUID agencyId, LocalDate from, LocalDate to);
}