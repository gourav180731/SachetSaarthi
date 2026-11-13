package in.sachetsaarthi.knowledge.domain;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

import java.time.Instant;
import java.util.UUID;

/**
 * Records the outcome of text extraction for a document version.
 */
@Entity
@Table(name = "knowledge_extractions")
public class KnowledgeExtraction {

    @Id
    @Column(name = "id", nullable = false, updatable = false)
    private UUID id;

    @Column(name = "version_id", nullable = false, updatable = false)
    private UUID versionId;

    @Column(name = "engine", nullable = false, length = 128)
    private String engine;

    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false, length = 32)
    private ProcessingStatus status;

    @Column(name = "extracted_text", columnDefinition = "text")
    private String extractedText;

    @Column(name = "normalized_text", columnDefinition = "text")
    private String normalizedText;

    @Column(name = "page_count")
    private Integer pageCount;

    @Column(name = "text_checksum", length = 64)
    private String textChecksum;

    @Column(name = "error_message", columnDefinition = "text")
    private String errorMessage;

    @Column(name = "extracted_at", nullable = false, updatable = false)
    private Instant extractedAt;

    protected KnowledgeExtraction() {
    }

    public KnowledgeExtraction(UUID id, UUID versionId, String engine, ProcessingStatus status,
                              String extractedText, String normalizedText, Integer pageCount,
                              String textChecksum, String errorMessage) {
        this.id = id;
        this.versionId = versionId;
        this.engine = engine;
        this.status = status;
        this.extractedText = extractedText;
        this.normalizedText = normalizedText;
        this.pageCount = pageCount;
        this.textChecksum = textChecksum;
        this.errorMessage = errorMessage;
        this.extractedAt = Instant.now();
    }

    public UUID getId() {
        return id;
    }

    public UUID getVersionId() {
        return versionId;
    }

    public String getEngine() {
        return engine;
    }

    public ProcessingStatus getStatus() {
        return status;
    }

    public void setStatus(ProcessingStatus status) {
        this.status = status;
    }

    public String getExtractedText() {
        return extractedText;
    }

    public void setExtractedText(String extractedText) {
        this.extractedText = extractedText;
    }

    public String getNormalizedText() {
        return normalizedText;
    }

    public void setNormalizedText(String normalizedText) {
        this.normalizedText = normalizedText;
    }

    public Integer getPageCount() {
        return pageCount;
    }

    public void setPageCount(Integer pageCount) {
        this.pageCount = pageCount;
    }

    public String getTextChecksum() {
        return textChecksum;
    }

    public void setTextChecksum(String textChecksum) {
        this.textChecksum = textChecksum;
    }

    public String getErrorMessage() {
        return errorMessage;
    }

    public void setErrorMessage(String errorMessage) {
        this.errorMessage = errorMessage;
    }

    public Instant getExtractedAt() {
        return extractedAt;
    }
}
