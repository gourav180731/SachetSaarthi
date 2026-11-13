package in.sachetsaarthi.knowledge.api;

import in.sachetsaarthi.knowledge.domain.KnowledgeDocument;
import in.sachetsaarthi.knowledge.domain.KnowledgeDocumentVersion;
import in.sachetsaarthi.knowledge.dto.ApprovalRequest;
import in.sachetsaarthi.knowledge.dto.DocumentUploadRequest;
import in.sachetsaarthi.knowledge.dto.KnowledgeChunkResponse;
import in.sachetsaarthi.knowledge.dto.KnowledgeDocumentResponse;
import in.sachetsaarthi.knowledge.dto.KnowledgeSearchResponse;
import in.sachetsaarthi.knowledge.retrieval.KnowledgeRetrievalService;
import in.sachetsaarthi.knowledge.service.DocumentProcessingService;
import in.sachetsaarthi.knowledge.service.KnowledgeApprovalService;
import in.sachetsaarthi.knowledge.service.KnowledgeDocumentService;
import in.sachetsaarthi.knowledge.domain.ApprovalStatus;
import in.sachetsaarthi.knowledge.domain.ProcessingStatus;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;
import java.util.UUID;

/**
 * Knowledge management REST API (Milestone 3). Versioned under {@code /api/v1/knowledge}.
 */
@RestController
@RequestMapping("/api/v1/knowledge")
@Tag(name = "Knowledge", description = "Emergency knowledge management")
public class KnowledgeController {

    private final KnowledgeDocumentService documentService;
    private final DocumentProcessingService processingService;
    private final KnowledgeApprovalService approvalService;
    private final KnowledgeRetrievalService retrievalService;

    public KnowledgeController(KnowledgeDocumentService documentService,
                              DocumentProcessingService processingService,
                              KnowledgeApprovalService approvalService,
                              KnowledgeRetrievalService retrievalService) {
        this.documentService = documentService;
        this.processingService = processingService;
        this.approvalService = approvalService;
        this.retrievalService = retrievalService;
    }

    @PostMapping(value = "/documents", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    @Operation(summary = "Upload a knowledge document")
    public ResponseEntity<KnowledgeDocumentResponse> upload(
            @RequestParam("file") MultipartFile file,
            @RequestParam("title") String title,
            @RequestParam(value = "description", required = false) String description,
            @RequestParam(value = "language", defaultValue = "en") String language,
            @RequestParam(value = "disasterType", required = false) String disasterType,
            @RequestParam(value = "categoryId", required = false) UUID categoryId,
            @RequestParam(value = "sourceId", required = false) UUID sourceId) {
        KnowledgeDocument doc = documentService.upload(file, title, description, language, disasterType,
                categoryId, sourceId, "admin", 10L * 1024 * 1024);
        return ResponseEntity.status(HttpStatus.CREATED).body(toResponse(doc));
    }

    @GetMapping("/documents")
    @Operation(summary = "List knowledge documents")
    public ResponseEntity<Page<KnowledgeDocumentResponse>> list(
            @RequestParam(required = false) String approvalStatus,
            @RequestParam(required = false) String processingStatus,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {
        Page<KnowledgeDocument> result;
        if (approvalStatus != null) {
            result = documentService.listByApproval(ApprovalStatus.valueOf(approvalStatus.toUpperCase()), PageRequest.of(page, size));
        } else if (processingStatus != null) {
            result = documentService.listByProcessing(ProcessingStatus.valueOf(processingStatus.toUpperCase()), PageRequest.of(page, size));
        } else {
            result = documentService.list(PageRequest.of(page, size));
        }
        return ResponseEntity.ok(result.map(this::toResponse));
    }

    @GetMapping("/documents/{documentId}")
    @Operation(summary = "Get a knowledge document by id")
    public ResponseEntity<KnowledgeDocumentResponse> get(@PathVariable UUID documentId) {
        return ResponseEntity.ok(toResponse(documentService.getById(documentId)));
    }

    @GetMapping("/documents/{documentId}/status")
    @Operation(summary = "Get processing status")
    public ResponseEntity<KnowledgeDocumentResponse> status(@PathVariable UUID documentId) {
        return ResponseEntity.ok(toResponse(documentService.getById(documentId)));
    }

    @GetMapping("/documents/{documentId}/versions")
    @Operation(summary = "List document versions")
    public ResponseEntity<List<KnowledgeDocumentVersion>> versions(@PathVariable UUID documentId) {
        return ResponseEntity.ok(documentService.getVersions(documentId));
    }

    @GetMapping("/documents/{documentId}/chunks")
    @Operation(summary = "List chunks for a document")
    public ResponseEntity<List<KnowledgeChunkResponse>> chunks(@PathVariable UUID documentId) {
        List<KnowledgeChunkResponse> result = documentService.getChunks(documentId).stream()
                .map(KnowledgeChunkResponse::from).toList();
        return ResponseEntity.ok(result);
    }

    @PostMapping("/documents/{documentId}/process")
    @Operation(summary = "Process a document (extract, chunk, embed)")
    public ResponseEntity<KnowledgeDocumentResponse> process(@PathVariable UUID documentId) {
        KnowledgeDocumentVersion version = processingService.process(documentId, null, "admin");
        KnowledgeDocument doc = documentService.getById(documentId);
        return ResponseEntity.ok(toResponse(doc));
    }

    @PostMapping("/documents/{documentId}/submit-review")
    @Operation(summary = "Submit a document for review")
    public ResponseEntity<Void> submitReview(@PathVariable UUID documentId) {
        approvalService.submitForReview(documentId, null, "admin");
        return ResponseEntity.ok().build();
    }

    @PostMapping("/documents/{documentId}/approve")
    @Operation(summary = "Approve a document")
    public ResponseEntity<Void> approve(@PathVariable UUID documentId,
                                       @RequestBody(required = false) ApprovalRequest request) {
        String actor = (request != null && request.actor() != null) ? request.actor() : "admin";
        String reason = (request != null) ? request.reason() : null;
        approvalService.approve(documentId, null, actor, reason);
        return ResponseEntity.ok().build();
    }

    @PostMapping("/documents/{documentId}/reject")
    @Operation(summary = "Reject a document")
    public ResponseEntity<Void> reject(@PathVariable UUID documentId,
                                      @RequestBody(required = false) ApprovalRequest request) {
        String actor = (request != null && request.actor() != null) ? request.actor() : "admin";
        String reason = (request != null) ? request.reason() : "Rejected";
        approvalService.reject(documentId, null, actor, reason);
        return ResponseEntity.ok().build();
    }

    @PostMapping("/documents/{documentId}/withdraw")
    @Operation(summary = "Withdraw a document")
    public ResponseEntity<Void> withdraw(@PathVariable UUID documentId,
                                        @RequestBody(required = false) ApprovalRequest request) {
        String actor = (request != null && request.actor() != null) ? request.actor() : "admin";
        String reason = (request != null) ? request.reason() : "Withdrawn";
        approvalService.withdraw(documentId, null, actor, reason);
        return ResponseEntity.ok().build();
    }

    @GetMapping("/search")
    @Operation(summary = "Search knowledge (keyword + provenance)")
    public ResponseEntity<KnowledgeSearchResponse> search(
            @RequestParam(required = false) String query,
            @RequestParam(required = false) String language,
            @RequestParam(required = false) String category,
            @RequestParam(defaultValue = "10") int topK) {
        List<KnowledgeRetrievalService.KnowledgeRetrievalResult> results =
                retrievalService.search(query, language, category, topK);
        return ResponseEntity.ok(KnowledgeSearchResponse.from(results));
    }

    private KnowledgeDocumentResponse toResponse(KnowledgeDocument doc) {
        return new KnowledgeDocumentResponse(
                doc.getId(), doc.getTitle(), doc.getDescription(), doc.getOriginalFilename(),
                doc.getContentType(), doc.getFileSize(), doc.getChecksumSha256(),
                doc.getSourceId(), doc.getCategoryId(), doc.getDisasterType(), doc.getLanguage(),
                doc.getPublicationDate(), doc.getEffectiveDate(), doc.getReviewDate(), doc.getExpiryDate(),
                doc.getProcessingStatus(), doc.getApprovalStatus(), doc.getCurrentVersion(),
                doc.getUploadedAt(), doc.getUpdatedAt());
    }
}
