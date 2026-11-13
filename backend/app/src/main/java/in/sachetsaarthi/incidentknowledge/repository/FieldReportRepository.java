package in.sachetsaarthi.incidentknowledge.repository;

import in.sachetsaarthi.incidentknowledge.domain.FieldReport;
import in.sachetsaarthi.incidentknowledge.domain.FieldReportStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.UUID;

@Repository
public interface FieldReportRepository extends JpaRepository<FieldReport, UUID> {
    List<FieldReport> findByIncidentId(UUID incidentId);
    List<FieldReport> findByIncidentIdAndStatus(UUID incidentId, FieldReportStatus status);
    List<FieldReport> findByStatus(FieldReportStatus status);
    List<FieldReport> findTop50ByOrderByCreatedAtDesc();
}
