package in.sachetsaarthi.knowledge.repository;

import in.sachetsaarthi.knowledge.domain.KnowledgeChunk;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.UUID;

public interface KnowledgeChunkRepository extends JpaRepository<KnowledgeChunk, UUID> {

    List<KnowledgeChunk> findByVersionIdOrderByChunkIndexAsc(UUID versionId);

    List<KnowledgeChunk> findByVersionId(UUID versionId);

    List<KnowledgeChunk> findByDocumentId(UUID documentId);

    @Query("SELECT c FROM KnowledgeChunk c WHERE c.versionId IN :versionIds")
    List<KnowledgeChunk> findByVersionIds(@Param("versionIds") List<UUID> versionIds);
}
