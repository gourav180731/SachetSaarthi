package in.sachetsaarthi.knowledge.repository;

import in.sachetsaarthi.knowledge.domain.KnowledgeSource;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.UUID;

public interface KnowledgeSourceRepository extends JpaRepository<KnowledgeSource, UUID> {
}
