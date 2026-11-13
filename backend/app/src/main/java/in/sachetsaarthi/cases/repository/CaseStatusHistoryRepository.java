package in.sachetsaarthi.cases.repository;

import in.sachetsaarthi.cases.domain.CaseStatusHistory;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.UUID;

@Repository
public interface CaseStatusHistoryRepository extends JpaRepository<CaseStatusHistory, UUID> {
    List<CaseStatusHistory> findByCaseIdOrderByRecordedAtAsc(UUID caseId);
}
