package in.sachetsaarthi.knowledge.repository;

import in.sachetsaarthi.knowledge.domain.KnowledgeDocumentVersion;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface KnowledgeDocumentVersionRepository extends JpaRepository<KnowledgeDocumentVersion, UUID> {

    List<KnowledgeDocumentVersion> findByDocumentIdOrderByVersionNumberAsc(UUID documentId);

    Optional<KnowledgeDocumentVersion> findByDocumentIdAndVersionNumber(UUID documentId, int versionNumber);

    Optional<KnowledgeDocumentVersion> findByDocumentIdAndCurrentTrue(UUID documentId);
}
