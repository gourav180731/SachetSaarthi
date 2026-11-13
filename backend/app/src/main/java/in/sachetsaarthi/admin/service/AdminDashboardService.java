package in.sachetsaarthi.admin.service;

import in.sachetsaarthi.admin.domain.AdminDashboardMetrics;
import in.sachetsaarthi.alerts.domain.AlertStatus;
import in.sachetsaarthi.alerts.repository.AlertRepository;
import in.sachetsaarthi.knowledge.domain.ApprovalStatus;
import in.sachetsaarthi.knowledge.domain.KnowledgeDocument;
import in.sachetsaarthi.knowledge.domain.KnowledgeDocumentVersion;
import in.sachetsaarthi.knowledge.repository.KnowledgeDocumentRepository;
import in.sachetsaarthi.knowledge.repository.KnowledgeDocumentVersionRepository;
import in.sachetsaarthi.knowledge.service.KnowledgeApprovalService;
import in.sachetsaarthi.notification.service.CitizenNotificationService;
import in.sachetsaarthi.safety.domain.SafetyAuditLog;
import in.sachetsaarthi.safety.repository.SafetyAuditLogRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

/**
 * Service orchestrating administrative metrics, safety audits, and emergency knowledge approvals.
 */
@Service
public class AdminDashboardService {

    private static final Logger log = LoggerFactory.getLogger(AdminDashboardService.class);

    private final AlertRepository alertRepository;
    private final KnowledgeDocumentRepository documentRepository;
    private final KnowledgeDocumentVersionRepository versionRepository;
    private final KnowledgeApprovalService approvalService;
    private final SafetyAuditLogRepository safetyAuditRepository;
    private final CitizenNotificationService notificationService;

    public AdminDashboardService(
            AlertRepository alertRepository,
            KnowledgeDocumentRepository documentRepository,
            KnowledgeDocumentVersionRepository versionRepository,
            KnowledgeApprovalService approvalService,
            SafetyAuditLogRepository safetyAuditRepository,
            CitizenNotificationService notificationService
    ) {
        this.alertRepository = alertRepository;
        this.documentRepository = documentRepository;
        this.versionRepository = versionRepository;
        this.approvalService = approvalService;
        this.safetyAuditRepository = safetyAuditRepository;
        this.notificationService = notificationService;
    }

    public AdminDashboardMetrics getMetrics() {
        long totalAlerts = alertRepository.count();
        long activeAlerts = alertRepository.findByStatus(AlertStatus.ACTIVE, Pageable.unpaged()).getTotalElements();

        long totalDocs = documentRepository.count();
        long pendingReview = documentRepository.findByApprovalStatus(ApprovalStatus.PENDING_REVIEW, Pageable.unpaged()).getTotalElements();
        long approvedDocs = documentRepository.findByApprovalStatus(ApprovalStatus.APPROVED, Pageable.unpaged()).getTotalElements();

        long totalSafety = safetyAuditRepository.count();
        long safetyViolations = safetyAuditRepository.countByApprovedFalse();
        long escalations = safetyAuditRepository.countByEscalationTriggeredTrue();

        int subscribers = notificationService.getSubscriptionCount();

        String healthStatus = "HEALTHY";
        if (safetyViolations > 100) {
            healthStatus = "CAUTION";
        }

        return new AdminDashboardMetrics(
                totalAlerts,
                activeAlerts,
                totalDocs,
                pendingReview,
                approvedDocs,
                totalSafety,
                safetyViolations,
                escalations,
                subscribers,
                healthStatus,
                Instant.now()
        );
    }

    public List<KnowledgeDocument> getPendingKnowledgeDocuments() {
        return documentRepository.findByApprovalStatus(ApprovalStatus.PENDING_REVIEW, PageRequest.of(0, 50)).getContent();
    }

    public List<SafetyAuditLog> getRecentSafetyViolations() {
        return safetyAuditRepository.findByApprovedFalseOrderByCreatedAtDesc();
    }

    public List<SafetyAuditLog> getAllSafetyLogs() {
        return safetyAuditRepository.findAll();
    }

    @Transactional
    public void approveDocument(UUID documentId, UUID versionId, String reviewer, String reason) {
        UUID effectiveVersionId = versionId;
        if (effectiveVersionId == null) {
            List<KnowledgeDocumentVersion> versions = versionRepository.findByDocumentIdOrderByVersionNumberAsc(documentId);
            if (!versions.isEmpty()) {
                effectiveVersionId = versions.get(versions.size() - 1).getId();
            }
        }
        approvalService.approve(documentId, effectiveVersionId, reviewer, reason);
        log.info("Admin approved knowledge document: id={}, version={}, reviewer='{}'", documentId, effectiveVersionId, reviewer);
    }

    @Transactional
    public void rejectDocument(UUID documentId, UUID versionId, String reviewer, String reason) {
        UUID effectiveVersionId = versionId;
        if (effectiveVersionId == null) {
            List<KnowledgeDocumentVersion> versions = versionRepository.findByDocumentIdOrderByVersionNumberAsc(documentId);
            if (!versions.isEmpty()) {
                effectiveVersionId = versions.get(versions.size() - 1).getId();
            }
        }
        approvalService.reject(documentId, effectiveVersionId, reviewer, reason);
        log.info("Admin rejected knowledge document: id={}, version={}, reviewer='{}', reason='{}'", documentId, effectiveVersionId, reviewer, reason);
    }
}
