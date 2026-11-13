package in.sachetsaarthi.knowledge.service;

import in.sachetsaarthi.knowledge.domain.ApprovalStatus;
import in.sachetsaarthi.knowledge.domain.KnowledgeApprovalHistory;
import in.sachetsaarthi.knowledge.domain.KnowledgeDocument;
import in.sachetsaarthi.knowledge.domain.KnowledgeDocumentVersion;
import in.sachetsaarthi.knowledge.domain.ProcessingStatus;
import in.sachetsaarthi.knowledge.repository.KnowledgeApprovalHistoryRepository;
import in.sachetsaarthi.knowledge.repository.KnowledgeDocumentRepository;
import in.sachetsaarthi.knowledge.repository.KnowledgeDocumentVersionRepository;
import in.sachetsaarthi.common.error.ResourceNotFoundException;
import in.sachetsaarthi.common.error.ValidationException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

/**
 * Knowledge approval workflow: submit review, approve, reject, withdraw.
 *
 * <p>Unapproved documents are never eligible for trusted retrieval. Approval and
 * processing status are independent (docs/ai/KNOWLEDGE_MANAGEMENT.md).</p>
 */
@Service
public class KnowledgeApprovalService {

    private final KnowledgeDocumentRepository documentRepository;
    private final KnowledgeDocumentVersionRepository versionRepository;
    private final KnowledgeApprovalHistoryRepository historyRepository;

    public KnowledgeApprovalService(KnowledgeDocumentRepository documentRepository,
                                   KnowledgeDocumentVersionRepository versionRepository,
                                   KnowledgeApprovalHistoryRepository historyRepository) {
        this.documentRepository = documentRepository;
        this.versionRepository = versionRepository;
        this.historyRepository = historyRepository;
    }

    @Transactional
    public void submitForReview(UUID documentId, UUID versionId, String actor) {
        KnowledgeDocument doc = getDocument(documentId);
        KnowledgeDocumentVersion version = resolveVersion(documentId, versionId);
        if (version.getProcessingStatus() != ProcessingStatus.CHUNKED
                && version.getProcessingStatus() != ProcessingStatus.INDEXED) {
            throw new ValidationException("Document must be processed (chunked) before review. Current: "
                    + version.getProcessingStatus());
        }
        version.setApprovalStatus(ApprovalStatus.PENDING_REVIEW);
        versionRepository.save(version);
        doc.setApprovalStatus(ApprovalStatus.PENDING_REVIEW);
        documentRepository.save(doc);
        recordHistory(documentId, version.getId(), "SUBMIT_REVIEW", actor, null);
    }

    @Transactional
    public void approve(UUID documentId, UUID versionId, String actor, String reason) {
        KnowledgeDocument doc = getDocument(documentId);
        KnowledgeDocumentVersion version = resolveVersion(documentId, versionId);
        if (version.getProcessingStatus() != ProcessingStatus.CHUNKED
                && version.getProcessingStatus() != ProcessingStatus.INDEXED) {
            throw new ValidationException("Cannot approve an unprocessed document");
        }
        // Unset current flag on previous version.
        versionRepository.findByDocumentIdAndCurrentTrue(documentId).ifPresent(prev -> {
            prev.setCurrent(false);
            versionRepository.save(prev);
        });
        version.setApprovalStatus(ApprovalStatus.APPROVED);
        version.setApprovedBy(actor);
        version.setApprovedAt(Instant.now());
        version.setCurrent(true);
        versionRepository.save(version);

        doc.setApprovalStatus(ApprovalStatus.APPROVED);
        doc.setCurrentVersion(version.getVersionNumber());
        // Set validity dates if not already set.
        if (doc.getEffectiveDate() == null) {
            doc.setEffectiveDate(Instant.now());
        }
        documentRepository.save(doc);

        recordHistory(documentId, version.getId(), "APPROVE", actor, reason);
    }

    @Transactional
    public void reject(UUID documentId, UUID versionId, String actor, String reason) {
        KnowledgeDocument doc = getDocument(documentId);
        KnowledgeDocumentVersion version = resolveVersion(documentId, versionId);
        version.setApprovalStatus(ApprovalStatus.REJECTED);
        version.setRejectionReason(reason);
        versionRepository.save(version);

        // Only update document-level status if no approved version exists.
        if (doc.getCurrentVersion() == null) {
            doc.setApprovalStatus(ApprovalStatus.REJECTED);
            documentRepository.save(doc);
        }
        recordHistory(documentId, version.getId(), "REJECT", actor, reason);
    }

    @Transactional
    public void withdraw(UUID documentId, UUID versionId, String actor, String reason) {
        KnowledgeDocument doc = getDocument(documentId);
        KnowledgeDocumentVersion version = resolveVersion(documentId, versionId);
        version.setApprovalStatus(ApprovalStatus.WITHDRAWN);
        versionRepository.save(version);

        doc.setApprovalStatus(ApprovalStatus.WITHDRAWN);
        doc.setWithdrawnAt(Instant.now());
        doc.setWithdrawalReason(reason);
        doc.setCurrentVersion(null);
        documentRepository.save(doc);

        recordHistory(documentId, version.getId(), "WITHDRAW", actor, reason);
    }

    private KnowledgeDocument getDocument(UUID documentId) {
        return documentRepository.findById(documentId)
                .orElseThrow(() -> new ResourceNotFoundException("Knowledge document not found: " + documentId));
    }

    private KnowledgeDocumentVersion resolveVersion(UUID documentId, UUID versionId) {
        if (versionId != null) {
            KnowledgeDocumentVersion v = versionRepository.findById(versionId)
                    .orElseThrow(() -> new ResourceNotFoundException("Version not found: " + versionId));
            if (!v.getDocumentId().equals(documentId)) {
                throw new ValidationException("Version does not belong to document");
            }
            return v;
        }
        return versionRepository.findByDocumentIdAndCurrentTrue(documentId)
                .orElseThrow(() -> new ResourceNotFoundException("No current version for document: " + documentId));
    }

    private void recordHistory(UUID documentId, UUID versionId, String action, String actor, String reason) {
        KnowledgeApprovalHistory history = new KnowledgeApprovalHistory(
                UUID.randomUUID(), documentId, versionId, action, actor, reason);
        historyRepository.save(history);
    }
}
