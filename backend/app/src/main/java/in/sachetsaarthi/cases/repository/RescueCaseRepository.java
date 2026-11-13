package in.sachetsaarthi.cases.repository;

import in.sachetsaarthi.cases.domain.CaseCategory;
import in.sachetsaarthi.cases.domain.CasePriority;
import in.sachetsaarthi.cases.domain.CaseStatus;
import in.sachetsaarthi.cases.domain.RescueCase;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface RescueCaseRepository extends JpaRepository<RescueCase, UUID> {
    Optional<RescueCase> findByCaseNumber(String caseNumber);
    List<RescueCase> findByIncidentId(UUID incidentId);
    List<RescueCase> findByStatus(CaseStatus status);
    List<RescueCase> findByIncidentIdAndStatus(UUID incidentId, CaseStatus status);
    List<RescueCase> findByPriority(CasePriority priority);
    List<RescueCase> findByCategory(CaseCategory category);
    List<RescueCase> findByConversationId(UUID conversationId);
    List<RescueCase> findTop50ByOrderByReportedAtDesc();
}
