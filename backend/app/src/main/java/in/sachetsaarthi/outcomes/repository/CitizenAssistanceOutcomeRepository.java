package in.sachetsaarthi.outcomes.repository;

import in.sachetsaarthi.outcomes.domain.CitizenAssistanceOutcome;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface CitizenAssistanceOutcomeRepository extends JpaRepository<CitizenAssistanceOutcome, UUID> {
    List<CitizenAssistanceOutcome> findByIncidentId(UUID incidentId);
    Optional<CitizenAssistanceOutcome> findByCaseId(UUID caseId);
    List<CitizenAssistanceOutcome> findByConversationId(UUID conversationId);
}
