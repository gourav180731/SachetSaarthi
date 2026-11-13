package in.sachetsaarthi.admin.domain;

import java.time.Instant;

/**
 * Real-time operational metrics for disaster management administrators and auditors.
 */
public record AdminDashboardMetrics(
        long totalAlerts,
        long activeAlerts,
        long totalKnowledgeDocuments,
        long pendingKnowledgeReview,
        long approvedKnowledgeDocuments,
        long totalSafetyEvaluations,
        long safetyViolationsIntercepted,
        long escalationsTriggered,
        int activePushSubscribers,
        String systemHealthStatus,
        Instant generatedAt
) {
}
