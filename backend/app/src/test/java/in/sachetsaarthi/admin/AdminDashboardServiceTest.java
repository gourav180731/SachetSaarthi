package in.sachetsaarthi.admin;

import in.sachetsaarthi.admin.domain.AdminDashboardMetrics;
import in.sachetsaarthi.admin.service.AdminDashboardService;
import in.sachetsaarthi.alerts.domain.AlertStatus;
import in.sachetsaarthi.alerts.repository.AlertRepository;
import in.sachetsaarthi.knowledge.domain.ApprovalStatus;
import in.sachetsaarthi.knowledge.domain.KnowledgeDocumentVersion;
import in.sachetsaarthi.knowledge.repository.KnowledgeDocumentRepository;
import in.sachetsaarthi.knowledge.repository.KnowledgeDocumentVersionRepository;
import in.sachetsaarthi.knowledge.service.KnowledgeApprovalService;
import in.sachetsaarthi.notification.service.CitizenNotificationService;
import in.sachetsaarthi.safety.repository.SafetyAuditLogRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;

import java.util.List;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class AdminDashboardServiceTest {

    @Mock
    private AlertRepository alertRepository;
    @Mock
    private KnowledgeDocumentRepository documentRepository;
    @Mock
    private KnowledgeDocumentVersionRepository versionRepository;
    @Mock
    private KnowledgeApprovalService approvalService;
    @Mock
    private SafetyAuditLogRepository safetyAuditRepository;
    @Mock
    private CitizenNotificationService notificationService;

    private AdminDashboardService adminDashboardService;

    @BeforeEach
    void setUp() {
        adminDashboardService = new AdminDashboardService(
                alertRepository,
                documentRepository,
                versionRepository,
                approvalService,
                safetyAuditRepository,
                notificationService
        );
    }

    @Test
    @DisplayName("getMetrics aggregates counts across repositories accurately")
    void testGetMetrics() {
        when(alertRepository.count()).thenReturn(15L);
        when(alertRepository.findByStatus(eq(AlertStatus.ACTIVE), any(Pageable.class)))
                .thenReturn(new PageImpl<>(List.of()));
        when(documentRepository.count()).thenReturn(40L);
        when(documentRepository.findByApprovalStatus(eq(ApprovalStatus.PENDING_REVIEW), any(Pageable.class)))
                .thenReturn(new PageImpl<>(List.of()));
        when(documentRepository.findByApprovalStatus(eq(ApprovalStatus.APPROVED), any(Pageable.class)))
                .thenReturn(new PageImpl<>(List.of()));
        when(safetyAuditRepository.count()).thenReturn(120L);
        when(safetyAuditRepository.countByApprovedFalse()).thenReturn(5L);
        when(safetyAuditRepository.countByEscalationTriggeredTrue()).thenReturn(2L);
        when(notificationService.getSubscriptionCount()).thenReturn(250);

        AdminDashboardMetrics metrics = adminDashboardService.getMetrics();

        assertThat(metrics.totalAlerts()).isEqualTo(15L);
        assertThat(metrics.totalKnowledgeDocuments()).isEqualTo(40L);
        assertThat(metrics.totalSafetyEvaluations()).isEqualTo(120L);
        assertThat(metrics.safetyViolationsIntercepted()).isEqualTo(5L);
        assertThat(metrics.escalationsTriggered()).isEqualTo(2L);
        assertThat(metrics.activePushSubscribers()).isEqualTo(250);
        assertThat(metrics.systemHealthStatus()).isEqualTo("HEALTHY");
    }

    @Test
    @DisplayName("approveDocument resolves latest version and delegates to KnowledgeApprovalService")
    void testApproveDocument() {
        UUID docId = UUID.randomUUID();
        UUID versionId = UUID.randomUUID();
        KnowledgeDocumentVersion ver = new KnowledgeDocumentVersion(versionId, docId, 1, "test.pdf", "storage/path", "application/pdf", 1024L, "checksum");
        when(versionRepository.findByDocumentIdOrderByVersionNumberAsc(docId)).thenReturn(List.of(ver));

        adminDashboardService.approveDocument(docId, null, "admin-user", "Looks good");

        verify(approvalService).approve(docId, versionId, "admin-user", "Looks good");
    }

    @Test
    @DisplayName("rejectDocument delegates to KnowledgeApprovalService")
    void testRejectDocument() {
        UUID docId = UUID.randomUUID();
        UUID versionId = UUID.randomUUID();
        KnowledgeDocumentVersion ver = new KnowledgeDocumentVersion(versionId, docId, 1, "test.pdf", "storage/path", "application/pdf", 1024L, "checksum");
        when(versionRepository.findByDocumentIdOrderByVersionNumberAsc(docId)).thenReturn(List.of(ver));

        adminDashboardService.rejectDocument(docId, null, "admin-user", "Inaccurate flood depth");

        verify(approvalService).reject(docId, versionId, "admin-user", "Inaccurate flood depth");
    }
}
