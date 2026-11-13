package in.sachetsaarthi.incidentknowledge.repository;

import in.sachetsaarthi.incidentknowledge.domain.IncidentKnowledgeRecord;
import in.sachetsaarthi.incidentknowledge.domain.IncidentKnowledgeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

@Repository
public interface IncidentKnowledgeRecordRepository extends JpaRepository<IncidentKnowledgeRecord, UUID> {

    List<IncidentKnowledgeRecord> findByIncidentId(UUID incidentId);

    List<IncidentKnowledgeRecord> findByIncidentIdAndKnowledgeType(UUID incidentId, IncidentKnowledgeType knowledgeType);

    @Query("SELECT k FROM IncidentKnowledgeRecord k WHERE k.incidentId = :incidentId AND k.approved = true AND k.withdrawn = false AND k.validFrom <= :now AND k.validUntil >= :now ORDER BY k.observedAt DESC")
    List<IncidentKnowledgeRecord> findActiveKnowledgeForIncident(@Param("incidentId") UUID incidentId, @Param("now") Instant now);

    @Query("SELECT k FROM IncidentKnowledgeRecord k WHERE k.approved = true AND k.withdrawn = false AND k.validFrom <= :now AND k.validUntil >= :now ORDER BY k.observedAt DESC")
    List<IncidentKnowledgeRecord> findAllActiveKnowledge(@Param("now") Instant now);
}
