package in.sachetsaarthi.knowledge.repository;

import in.sachetsaarthi.knowledge.domain.ApprovalStatus;
import in.sachetsaarthi.knowledge.domain.KnowledgeDocument;
import in.sachetsaarthi.knowledge.domain.ProcessingStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.Instant;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface KnowledgeDocumentRepository extends JpaRepository<KnowledgeDocument, UUID> {

    Optional<KnowledgeDocument> findByChecksumSha256(String checksum);

    Page<KnowledgeDocument> findByApprovalStatus(ApprovalStatus status, Pageable pageable);

    Page<KnowledgeDocument> findByProcessingStatus(ProcessingStatus status, Pageable pageable);

    List<KnowledgeDocument> findByApprovalStatusAndExpiryDateBefore(ApprovalStatus status, Instant now);

    @Query("SELECT d FROM KnowledgeDocument d WHERE d.approvalStatus = :status " +
            "AND (d.expiryDate IS NULL OR d.expiryDate > :now) " +
            "AND (d.effectiveDate IS NULL OR d.effectiveDate <= :now)")
    List<KnowledgeDocument> findEligibleForRetrieval(@Param("status") ApprovalStatus status, @Param("now") Instant now);
}
