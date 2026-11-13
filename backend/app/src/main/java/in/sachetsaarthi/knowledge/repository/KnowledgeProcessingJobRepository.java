package in.sachetsaarthi.knowledge.repository;

import in.sachetsaarthi.knowledge.domain.KnowledgeProcessingJob;
import in.sachetsaarthi.knowledge.domain.ProcessingStatus;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.UUID;

public interface KnowledgeProcessingJobRepository extends JpaRepository<KnowledgeProcessingJob, UUID> {

    List<KnowledgeProcessingJob> findByDocumentIdOrderByCreatedAtDesc(UUID documentId);

    List<KnowledgeProcessingJob> findByStatus(ProcessingStatus status);
}
