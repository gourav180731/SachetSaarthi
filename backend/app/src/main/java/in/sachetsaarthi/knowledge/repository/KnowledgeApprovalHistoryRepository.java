package in.sachetsaarthi.knowledge.repository;

import in.sachetsaarthi.knowledge.domain.KnowledgeApprovalHistory;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.UUID;

public interface KnowledgeApprovalHistoryRepository extends JpaRepository<KnowledgeApprovalHistory, UUID> {

    List<KnowledgeApprovalHistory> findByDocumentIdOrderByCreatedAtAsc(UUID documentId);
}
