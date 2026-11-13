package in.sachetsaarthi.safety.repository;

import in.sachetsaarthi.safety.domain.SafetyAuditLog;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.UUID;

@Repository
public interface SafetyAuditLogRepository extends JpaRepository<SafetyAuditLog, UUID> {
    List<SafetyAuditLog> findByConversationIdOrderByCreatedAtDesc(UUID conversationId);
    List<SafetyAuditLog> findByApprovedFalseOrderByCreatedAtDesc();
    long countByApprovedFalse();
    long countByEscalationTriggeredTrue();
}
