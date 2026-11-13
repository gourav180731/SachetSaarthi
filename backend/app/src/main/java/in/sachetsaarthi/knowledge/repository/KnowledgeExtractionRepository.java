package in.sachetsaarthi.knowledge.repository;

import in.sachetsaarthi.knowledge.domain.KnowledgeExtraction;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;
import java.util.UUID;

public interface KnowledgeExtractionRepository extends JpaRepository<KnowledgeExtraction, UUID> {

    Optional<KnowledgeExtraction> findByVersionId(UUID versionId);
}
