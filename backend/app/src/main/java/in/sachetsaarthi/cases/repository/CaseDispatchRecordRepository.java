package in.sachetsaarthi.cases.repository;

import in.sachetsaarthi.cases.domain.CaseDispatchRecord;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface CaseDispatchRecordRepository extends JpaRepository<CaseDispatchRecord, UUID> {
    List<CaseDispatchRecord> findByCaseId(UUID caseId);
    Optional<CaseDispatchRecord> findFirstByCaseIdOrderByDispatchedAtDesc(UUID caseId);
    List<CaseDispatchRecord> findByIncidentIdOrderByDispatchedAtDesc(UUID incidentId);
}
