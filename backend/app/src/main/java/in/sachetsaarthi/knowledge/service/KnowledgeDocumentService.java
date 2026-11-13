package in.sachetsaarthi.knowledge.service;

import in.sachetsaarthi.knowledge.domain.ApprovalStatus;
import in.sachetsaarthi.knowledge.domain.KnowledgeCategory;
import in.sachetsaarthi.knowledge.domain.KnowledgeChunk;
import in.sachetsaarthi.knowledge.domain.KnowledgeDocument;
import in.sachetsaarthi.knowledge.domain.KnowledgeDocumentVersion;
import in.sachetsaarthi.knowledge.domain.KnowledgeExtraction;
import in.sachetsaarthi.knowledge.domain.KnowledgeProcessingJob;
import in.sachetsaarthi.knowledge.domain.KnowledgeSource;
import in.sachetsaarthi.knowledge.domain.ProcessingStatus;
import in.sachetsaarthi.knowledge.repository.KnowledgeApprovalHistoryRepository;
import in.sachetsaarthi.knowledge.repository.KnowledgeCategoryRepository;
import in.sachetsaarthi.knowledge.repository.KnowledgeChunkRepository;
import in.sachetsaarthi.knowledge.repository.KnowledgeDocumentRepository;
import in.sachetsaarthi.knowledge.repository.KnowledgeDocumentVersionRepository;
import in.sachetsaarthi.knowledge.repository.KnowledgeExtractionRepository;
import in.sachetsaarthi.knowledge.repository.KnowledgeProcessingJobRepository;
import in.sachetsaarthi.knowledge.repository.KnowledgeSourceRepository;
import in.sachetsaarthi.knowledge.storage.DocumentStorage;
import in.sachetsaarthi.knowledge.storage.LocalDocumentStorage;
import in.sachetsaarthi.knowledge.validation.FileValidator;
import in.sachetsaarthi.common.error.ResourceNotFoundException;
import in.sachetsaarthi.common.error.ValidationException;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.time.Instant;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

/**
 * Core knowledge document service: upload, metadata registration, duplicate detection,
 * version creation, and retrieval. See docs/ai/KNOWLEDGE_MANAGEMENT.md.
 */
@Service
public class KnowledgeDocumentService {

    private final KnowledgeDocumentRepository documentRepository;
    private final KnowledgeDocumentVersionRepository versionRepository;
    private final KnowledgeSourceRepository sourceRepository;
    private final KnowledgeCategoryRepository categoryRepository;
    private final KnowledgeProcessingJobRepository jobRepository;
    private final DocumentStorage storage;

    public KnowledgeDocumentService(KnowledgeDocumentRepository documentRepository,
                                   KnowledgeDocumentVersionRepository versionRepository,
                                   KnowledgeSourceRepository sourceRepository,
                                   KnowledgeCategoryRepository categoryRepository,
                                   KnowledgeProcessingJobRepository jobRepository,
                                   DocumentStorage storage) {
        this.documentRepository = documentRepository;
        this.versionRepository = versionRepository;
        this.sourceRepository = sourceRepository;
        this.categoryRepository = categoryRepository;
        this.jobRepository = jobRepository;
        this.storage = storage;
    }

    /**
     * Uploads a document: validates, stores, registers metadata, creates version 1,
     * and creates a processing job. Does NOT process (extraction/chunking) — that is
     * triggered separately via {@link DocumentProcessingService}.
     */
    @Transactional
    public KnowledgeDocument upload(MultipartFile file, String title, String description,
                                   String language, String disasterType, UUID categoryId,
                                   UUID sourceId, String uploadedBy, long maxBytes) {
        byte[] bytes;
        try {
            bytes = file.getBytes();
        } catch (IOException e) {
            throw new ValidationException("Failed to read uploaded file: " + e.getMessage());
        }

        String originalFilename = file.getOriginalFilename();
        String sanitized = FileValidator.sanitizeFilename(originalFilename);
        String contentType = file.getContentType();
        FileValidator.validate(sanitized, bytes.length, contentType, maxBytes);

        // Duplicate detection by SHA-256.
        String checksum = LocalDocumentStorage.sha256(bytes);
        Optional<KnowledgeDocument> existing = documentRepository.findByChecksumSha256(checksum);
        if (existing.isPresent()) {
            throw new ValidationException("Duplicate document: a document with the same content already exists (id="
                    + existing.get().getId() + ")");
        }

        // Store the file.
        String storageId = storage.store(bytes, sanitized);

        // Create document metadata.
        KnowledgeDocument document = new KnowledgeDocument(
                UUID.randomUUID(),
                title != null && !title.isBlank() ? title : sanitized,
                sanitized,
                storageId,
                contentType != null ? contentType : "application/octet-stream",
                bytes.length,
                checksum,
                language != null ? language : "en",
                uploadedBy
        );
        document.setDescription(description);
        document.setDisasterType(disasterType);
        document.setCategoryId(categoryId);
        document.setSourceId(sourceId);
        documentRepository.save(document);

        // Create version 1.
        KnowledgeDocumentVersion version = new KnowledgeDocumentVersion(
                UUID.randomUUID(),
                document.getId(),
                1,
                sanitized,
                storageId,
                contentType != null ? contentType : "application/octet-stream",
                bytes.length,
                checksum
        );
        version.setCurrent(true);
        versionRepository.save(version);
        document.setCurrentVersion(1);
        documentRepository.save(document);

        // Create processing job.
        KnowledgeProcessingJob job = new KnowledgeProcessingJob(
                UUID.randomUUID(), document.getId(), version.getId(), "FULL_PROCESSING");
        jobRepository.save(job);

        return document;
    }

    @Transactional(readOnly = true)
    public Page<KnowledgeDocument> list(Pageable pageable) {
        return documentRepository.findAll(pageable);
    }

    @Transactional(readOnly = true)
    public Page<KnowledgeDocument> listByApproval(ApprovalStatus status, Pageable pageable) {
        return documentRepository.findByApprovalStatus(status, pageable);
    }

    @Transactional(readOnly = true)
    public Page<KnowledgeDocument> listByProcessing(ProcessingStatus status, Pageable pageable) {
        return documentRepository.findByProcessingStatus(status, pageable);
    }

    @Transactional(readOnly = true)
    public KnowledgeDocument getById(UUID id) {
        return documentRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Knowledge document not found: " + id));
    }

    @Transactional(readOnly = true)
    public List<KnowledgeDocumentVersion> getVersions(UUID documentId) {
        if (!documentRepository.existsById(documentId)) {
            throw new ResourceNotFoundException("Knowledge document not found: " + documentId);
        }
        return versionRepository.findByDocumentIdOrderByVersionNumberAsc(documentId);
    }

    @Transactional(readOnly = true)
    public KnowledgeDocumentVersion getCurrentVersion(UUID documentId) {
        return versionRepository.findByDocumentIdAndCurrentTrue(documentId)
                .orElseThrow(() -> new ResourceNotFoundException("No current version for document: " + documentId));
    }

    @Transactional(readOnly = true)
    public List<KnowledgeChunk> getChunks(UUID documentId) {
        if (!documentRepository.existsById(documentId)) {
            throw new ResourceNotFoundException("Knowledge document not found: " + documentId);
        }
        return knowledgeChunkRepository.findByDocumentId(documentId);
    }

    // Injected lazily to avoid circular dependency.
    private KnowledgeChunkRepository knowledgeChunkRepository;

    @org.springframework.beans.factory.annotation.Autowired
    public void setKnowledgeChunkRepository(KnowledgeChunkRepository repo) {
        this.knowledgeChunkRepository = repo;
    }

    @Transactional
    public void updateValidity(UUID documentId, Instant effectiveDate, Instant expiryDate, Instant reviewDate) {
        KnowledgeDocument doc = getById(documentId);
        doc.setEffectiveDate(effectiveDate);
        doc.setExpiryDate(expiryDate);
        doc.setReviewDate(reviewDate);
        documentRepository.save(doc);
    }

    @Transactional
    public void delete(UUID documentId, String actor) {
        KnowledgeDocument doc = getById(documentId);
        // Delete stored file.
        KnowledgeDocumentVersion current = versionRepository.findByDocumentIdAndCurrentTrue(documentId).orElse(null);
        if (current != null) {
            storage.delete(current.getStorageIdentifier());
        }
        documentRepository.delete(doc);
    }
}
