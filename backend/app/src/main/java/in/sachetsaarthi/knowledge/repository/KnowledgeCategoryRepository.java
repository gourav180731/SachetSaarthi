package in.sachetsaarthi.knowledge.repository;

import in.sachetsaarthi.knowledge.domain.KnowledgeCategory;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface KnowledgeCategoryRepository extends JpaRepository<KnowledgeCategory, UUID> {
    Optional<KnowledgeCategory> findByName(String name);
    List<KnowledgeCategory> findByActiveTrue();
}
