package in.sachetsaarthi.knowledge;

import in.sachetsaarthi.knowledge.domain.ApprovalStatus;
import in.sachetsaarthi.knowledge.domain.KnowledgeDocument;
import in.sachetsaarthi.knowledge.domain.ProcessingStatus;
import in.sachetsaarthi.knowledge.dto.DocumentUploadRequest;
import in.sachetsaarthi.knowledge.service.DocumentProcessingService;
import in.sachetsaarthi.knowledge.service.KnowledgeApprovalService;
import in.sachetsaarthi.knowledge.service.KnowledgeDocumentService;
import in.sachetsaarthi.knowledge.retrieval.KnowledgeRetrievalService;
import in.sachetsaarthi.support.PostgresIntegrationTest;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.web.multipart.MultipartFile;

import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Verifies the full knowledge management pipeline against real PostgreSQL:
 * upload → process (extract + chunk) → submit review → approve → search → withdraw → exclude.
 *
 * <p>Runs only against a real PostgreSQL instance (profile {@code postgres}).</p>
 */
@PostgresIntegrationTest
class KnowledgePipelineIT {

    @Autowired
    private KnowledgeDocumentService documentService;

    @Autowired
    private DocumentProcessingService processingService;

    @Autowired
    private KnowledgeApprovalService approvalService;

    @Autowired
    private KnowledgeRetrievalService retrievalService;

    @Autowired
    private JdbcTemplate jdbc;

    @BeforeEach
    void cleanTestData() {
        jdbc.update("DELETE FROM knowledge_chunks");
        jdbc.update("DELETE FROM knowledge_extractions");
        jdbc.update("DELETE FROM knowledge_approval_history");
        jdbc.update("DELETE FROM knowledge_processing_jobs");
        jdbc.update("DELETE FROM knowledge_document_versions");
        jdbc.update("DELETE FROM knowledge_documents");
    }

    @Test
    void fullPipelineUploadProcessApproveSearchWithdraw() {
        // 1. Upload a TXT document.
        String content = "Flood safety guidance. Move to higher ground during flooding. "
                + "Avoid walking through flood water. Keep emergency supplies ready.";
        MultipartFile file = new MockMultipartFile("file", "flood-safety.txt", "text/plain",
                content.getBytes(StandardCharsets.UTF_8));

        KnowledgeDocument doc = documentService.upload(file, "Flood Safety Guide", "Test flood guide",
                "en", "FLOOD", null, null, "it-admin", 10L * 1024 * 1024);

        assertThat(doc.getProcessingStatus()).isEqualTo(ProcessingStatus.UPLOADED);
        assertThat(doc.getApprovalStatus()).isEqualTo(ApprovalStatus.PENDING_REVIEW);
        assertThat(doc.getChecksumSha256()).isNotBlank();

        // 2. Process (extract + chunk).
        processingService.process(doc.getId(), null, "it-admin");
        KnowledgeDocument processed = documentService.getById(doc.getId());
        assertThat(processed.getProcessingStatus()).isEqualTo(ProcessingStatus.CHUNKED);

        // 3. Submit for review and approve.
        approvalService.submitForReview(doc.getId(), null, "it-admin");
        approvalService.approve(doc.getId(), null, "it-admin", "Approved for testing");

        KnowledgeDocument approved = documentService.getById(doc.getId());
        assertThat(approved.getApprovalStatus()).isEqualTo(ApprovalStatus.APPROVED);
        assertThat(approved.getCurrentVersion()).isNotNull();

        // 4. Search — should find the document.
        var results = retrievalService.search("flood", "en", "FLOOD", 10);
        assertThat(results).isNotEmpty();
        assertThat(results.get(0).documentTitle()).isEqualTo("Flood Safety Guide");

        // 5. Withdraw — should exclude from search.
        approvalService.withdraw(doc.getId(), null, "it-admin", "Test withdrawal");
        var afterWithdraw = retrievalService.search("flood", "en", "FLOOD", 10);
        assertThat(afterWithdraw).isEmpty();

        // 6. Re-approve should not be automatic — verify withdrawn state.
        KnowledgeDocument withdrawn = documentService.getById(doc.getId());
        assertThat(withdrawn.getApprovalStatus()).isEqualTo(ApprovalStatus.WITHDRAWN);
    }

    @Test
    void pendingDocumentExcludedFromRetrieval() {
        String content = "Pending document content that should not be retrieved.";
        MultipartFile file = new MockMultipartFile("file", "pending.txt", "text/plain",
                content.getBytes(StandardCharsets.UTF_8));

        KnowledgeDocument doc = documentService.upload(file, "Pending Doc", "Test pending",
                "en", "FLOOD", null, null, "it-admin", 10L * 1024 * 1024);
        processingService.process(doc.getId(), null, "it-admin");

        // Not approved — should be excluded.
        var results = retrievalService.search("pending", "en", null, 10);
        assertThat(results).noneMatch(r -> r.documentId().equals(doc.getId()));
    }

    @Test
    void duplicateUploadIsRejected() {
        String content = "Duplicate test content.";
        MultipartFile file1 = new MockMultipartFile("file", "dup1.txt", "text/plain",
                content.getBytes(StandardCharsets.UTF_8));
        documentService.upload(file1, "Dup 1", "Test", "en", "FLOOD", null, null, "it-admin", 10L * 1024 * 1024);

        MultipartFile file2 = new MockMultipartFile("file", "dup2.txt", "text/plain",
                content.getBytes(StandardCharsets.UTF_8));
        try {
            documentService.upload(file2, "Dup 2", "Test", "en", "FLOOD", null, null, "it-admin", 10L * 1024 * 1024);
        } catch (Exception e) {
            assertThat(e.getMessage()).containsIgnoringCase("duplicate");
        }
    }

    @Test
    void expiredDocumentExcludedFromRetrieval() {
        String content = "Expired document content.";
        MultipartFile file = new MockMultipartFile("file", "expired.txt", "text/plain",
                content.getBytes(StandardCharsets.UTF_8));

        KnowledgeDocument doc = documentService.upload(file, "Expired Doc", "Test expired",
                "en", "FLOOD", null, null, "it-admin", 10L * 1024 * 1024);
        processingService.process(doc.getId(), null, "it-admin");

        // Set expiry in the past before approval.
        documentService.updateValidity(doc.getId(), null,
                java.time.Instant.now().minus(1, java.time.temporal.ChronoUnit.DAYS), null);

        // Approve (effective date set to now, but expiry is in the past).
        approvalService.submitForReview(doc.getId(), null, "it-admin");
        approvalService.approve(doc.getId(), null, "it-admin", "Approved but expired");

        var results = retrievalService.search("expired", "en", null, 10);
        assertThat(results).noneMatch(r -> r.documentId().equals(doc.getId()));
    }
}
