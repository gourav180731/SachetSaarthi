package in.sachetsaarthi.irs.repository;

import in.sachetsaarthi.irs.domain.OperationalAuditEvent;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.UUID;

@Repository
public interface OperationalAuditEventRepository extends JpaRepository<OperationalAuditEvent, UUID> {
    List<OperationalAuditEvent> findByIncidentIdOrderByRecordedAtDesc(UUID incidentId);
    List<OperationalAuditEvent> findByModuleNameOrderByRecordedAtDesc(String moduleName);
    List<OperationalAuditEvent> findTop100ByOrderByRecordedAtDesc();
}
