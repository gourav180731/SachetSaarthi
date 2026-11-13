package in.sachetsaarthi.knowledge.domain;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

import java.time.Instant;
import java.util.UUID;

/**
 * A chunk of extracted knowledge text, traceable to its document and version.
 */
@Entity
@Table(name = "knowledge_chunks")
public class KnowledgeChunk {

    @Id
    @Column(name = "id", nullable = false, updatable = false)
    private UUID id;

    @Column(name = "document_id", nullable = false, updatable = false)
    private UUID documentId;

    @Column(name = "version_id", nullable = false, updatable = false)
    private UUID versionId;

    @Column(name = "chunk_index", nullable = false)
    private int chunkIndex;

    @Column(name = "text", nullable = false, columnDefinition = "text")
    private String text;

    @Column(name = "normalized_text", columnDefinition = "text")
    private String normalizedText;

    @Column(name = "page_number")
    private Integer pageNumber;

    @Column(name = "section_heading", length = 512)
    private String sectionHeading;

    @Column(name = "language", nullable = false, length = 16)
    private String language;

    @Column(name = "category", length = 128)
    private String category;

    @Column(name = "token_estimate")
    private Integer tokenEstimate;

    @Column(name = "checksum", nullable = false, length = 64)
    private String checksum;

    @Column(name = "created_at", nullable = false, updatable = false)
    private Instant createdAt;

    protected KnowledgeChunk() {
    }

    public KnowledgeChunk(UUID id, UUID documentId, UUID versionId, int chunkIndex, String text,
                         String normalizedText, Integer pageNumber, String sectionHeading,
                         String language, String category, int tokenEstimate, String checksum) {
        this.id = id;
        this.documentId = documentId;
        this.versionId = versionId;
        this.chunkIndex = chunkIndex;
        this.text = text;
        this.normalizedText = normalizedText;
        this.pageNumber = pageNumber;
        this.sectionHeading = sectionHeading;
        this.language = language;
        this.category = category;
        this.tokenEstimate = tokenEstimate;
        this.checksum = checksum;
        this.createdAt = Instant.now();
    }

    public UUID getId() {
        return id;
    }

    public UUID getDocumentId() {
        return documentId;
    }

    public UUID getVersionId() {
        return versionId;
    }

    public int getChunkIndex() {
        return chunkIndex;
    }

    public String getText() {
        return text;
    }

    public String getNormalizedText() {
        return normalizedText;
    }

    public Integer getPageNumber() {
        return pageNumber;
    }

    public String getSectionHeading() {
        return sectionHeading;
    }

    public String getLanguage() {
        return language;
    }

    public String getCategory() {
        return category;
    }

    public Integer getTokenEstimate() {
        return tokenEstimate;
    }

    public String getChecksum() {
        return checksum;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }
}
