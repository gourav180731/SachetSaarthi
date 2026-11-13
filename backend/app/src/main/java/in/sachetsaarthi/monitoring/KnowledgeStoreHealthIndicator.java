package in.sachetsaarthi.monitoring;

import in.sachetsaarthi.knowledge.domain.ApprovalStatus;
import in.sachetsaarthi.knowledge.repository.KnowledgeDocumentRepository;
import org.springframework.boot.health.contributor.Health;
import org.springframework.boot.health.contributor.HealthIndicator;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Component;

/**
 * Custom Actuator health indicator monitoring the emergency knowledge store.
 */
@Component
public class KnowledgeStoreHealthIndicator implements HealthIndicator {

    private final KnowledgeDocumentRepository documentRepository;

    public KnowledgeStoreHealthIndicator(KnowledgeDocumentRepository documentRepository) {
        this.documentRepository = documentRepository;
    }

    @Override
    public Health health() {
        try {
            long total = documentRepository.count();
            long approved = documentRepository.findByApprovalStatus(ApprovalStatus.APPROVED, Pageable.unpaged()).getTotalElements();
            return Health.up()
                    .withDetail("totalDocuments", total)
                    .withDetail("approvedDocuments", approved)
                    .build();
        } catch (Exception e) {
            return Health.down(e)
                    .withDetail("reason", "Knowledge repository check failed")
                    .build();
        }
    }
}
