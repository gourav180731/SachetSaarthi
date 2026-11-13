package in.sachetsaarthi.conversation.domain;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

import java.time.Instant;
import java.util.UUID;

/**
 * Entity holding extracted conversation context, memory, and periodic summaries.
 */
@Entity
@Table(name = "conversation_contexts")
public class ConversationContextSummary {

    @Id
    @Column(name = "id", nullable = false, updatable = false)
    private UUID id;

    @Column(name = "conversation_id", nullable = false, unique = true)
    private UUID conversationId;

    @Column(name = "context_summary", columnDefinition = "text")
    private String contextSummary;

    @Column(name = "current_hazard", length = 64)
    private String currentHazard;

    @Column(name = "vulnerability_info", columnDefinition = "text")
    private String vulnerabilityInfo;

    @Column(name = "unresolved_questions", columnDefinition = "text")
    private String unresolvedQuestions;

    @Column(name = "last_corrected_info", columnDefinition = "text")
    private String lastCorrectedInfo;

    @Column(name = "updated_at", nullable = false)
    private Instant updatedAt;

    public ConversationContextSummary() {
    }

    public ConversationContextSummary(UUID id, UUID conversationId, String contextSummary,
                                      String currentHazard, String vulnerabilityInfo,
                                      String unresolvedQuestions, String lastCorrectedInfo,
                                      Instant updatedAt) {
        this.id = id != null ? id : UUID.randomUUID();
        this.conversationId = conversationId;
        this.contextSummary = contextSummary;
        this.currentHazard = currentHazard;
        this.vulnerabilityInfo = vulnerabilityInfo;
        this.unresolvedQuestions = unresolvedQuestions;
        this.lastCorrectedInfo = lastCorrectedInfo;
        this.updatedAt = updatedAt != null ? updatedAt : Instant.now();
    }

    // Getters and Setters

    public UUID getId() {
        return id;
    }

    public void setId(UUID id) {
        this.id = id;
    }

    public UUID getConversationId() {
        return conversationId;
    }

    public void setConversationId(UUID conversationId) {
        this.conversationId = conversationId;
    }

    public String getContextSummary() {
        return contextSummary;
    }

    public void setContextSummary(String contextSummary) {
        this.contextSummary = contextSummary;
    }

    public String getCurrentHazard() {
        return currentHazard;
    }

    public void setCurrentHazard(String currentHazard) {
        this.currentHazard = currentHazard;
    }

    public String getVulnerabilityInfo() {
        return vulnerabilityInfo;
    }

    public void setVulnerabilityInfo(String vulnerabilityInfo) {
        this.vulnerabilityInfo = vulnerabilityInfo;
    }

    public String getUnresolvedQuestions() {
        return unresolvedQuestions;
    }

    public void setUnresolvedQuestions(String unresolvedQuestions) {
        this.unresolvedQuestions = unresolvedQuestions;
    }

    public String getLastCorrectedInfo() {
        return lastCorrectedInfo;
    }

    public void setLastCorrectedInfo(String lastCorrectedInfo) {
        this.lastCorrectedInfo = lastCorrectedInfo;
    }

    public Instant getUpdatedAt() {
        return updatedAt;
    }

    public void setUpdatedAt(Instant updatedAt) {
        this.updatedAt = updatedAt;
    }
}
