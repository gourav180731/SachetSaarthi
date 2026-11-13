package in.sachetsaarthi.outcomes.domain;

import jakarta.persistence.*;
import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "citizen_assistance_outcomes")
public class CitizenAssistanceOutcome {

    @Id
    private UUID id;

    @Column(name = "case_id")
    private UUID caseId;

    @Column(name = "conversation_id")
    private UUID conversationId;

    @Column(name = "incident_id")
    private UUID incidentId;

    @Column(name = "assistance_received", nullable = false)
    private boolean assistanceReceived;

    @Column(name = "outcome_rating")
    private Integer outcomeRating; // 1 to 5 stars

    @Column(name = "was_information_useful", nullable = false)
    private boolean wasInformationUseful;

    @Column(name = "was_answer_understandable", nullable = false)
    private boolean wasAnswerUnderstandable;

    @Column(name = "citizen_feedback_comments", columnDefinition = "TEXT")
    private String citizenFeedbackComments;

    @Column(name = "recorded_by")
    private String recordedBy; // CITIZEN, FIELD_OPERATOR, CALL_CENTER

    @Column(name = "recorded_at", nullable = false)
    private Instant recordedAt;

    public CitizenAssistanceOutcome() {
    }

    public CitizenAssistanceOutcome(UUID id, UUID caseId, UUID conversationId, UUID incidentId,
                                    boolean assistanceReceived, Integer outcomeRating,
                                    boolean wasInformationUseful, boolean wasAnswerUnderstandable,
                                    String citizenFeedbackComments, String recordedBy) {
        this.id = id != null ? id : UUID.randomUUID();
        this.caseId = caseId;
        this.conversationId = conversationId;
        this.incidentId = incidentId;
        this.assistanceReceived = assistanceReceived;
        this.outcomeRating = outcomeRating;
        this.wasInformationUseful = wasInformationUseful;
        this.wasAnswerUnderstandable = wasAnswerUnderstandable;
        this.citizenFeedbackComments = citizenFeedbackComments;
        this.recordedBy = recordedBy != null ? recordedBy : "CITIZEN";
        this.recordedAt = Instant.now();
    }

    // Getters and Setters
    public UUID getId() { return id; }
    public void setId(UUID id) { this.id = id; }

    public UUID getCaseId() { return caseId; }
    public void setCaseId(UUID caseId) { this.caseId = caseId; }

    public UUID getConversationId() { return conversationId; }
    public void setConversationId(UUID conversationId) { this.conversationId = conversationId; }

    public UUID getIncidentId() { return incidentId; }
    public void setIncidentId(UUID incidentId) { this.incidentId = incidentId; }

    public boolean isAssistanceReceived() { return assistanceReceived; }
    public void setAssistanceReceived(boolean assistanceReceived) { this.assistanceReceived = assistanceReceived; }

    public Integer getOutcomeRating() { return outcomeRating; }
    public void setOutcomeRating(Integer outcomeRating) { this.outcomeRating = outcomeRating; }

    public boolean isWasInformationUseful() { return wasInformationUseful; }
    public void setWasInformationUseful(boolean wasInformationUseful) { this.wasInformationUseful = wasInformationUseful; }

    public boolean isWasAnswerUnderstandable() { return wasAnswerUnderstandable; }
    public void setWasAnswerUnderstandable(boolean wasAnswerUnderstandable) { this.wasAnswerUnderstandable = wasAnswerUnderstandable; }

    public String getCitizenFeedbackComments() { return citizenFeedbackComments; }
    public void setCitizenFeedbackComments(String citizenFeedbackComments) { this.citizenFeedbackComments = citizenFeedbackComments; }

    public String getRecordedBy() { return recordedBy; }
    public void setRecordedBy(String recordedBy) { this.recordedBy = recordedBy; }

    public Instant getRecordedAt() { return recordedAt; }
    public void setRecordedAt(Instant recordedAt) { this.recordedAt = recordedAt; }
}
