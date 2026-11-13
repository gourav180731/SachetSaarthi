package in.sachetsaarthi.tickets.domain;

import jakarta.persistence.*;
import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "support_tickets")
public class SupportTicket {

    @Id
    private UUID id;

    @Column(name = "ticket_number", nullable = false, unique = true)
    private String ticketNumber;

    @Column(name = "conversation_id")
    private UUID conversationId;

    @Column(name = "citizen_token_hash")
    private String citizenTokenHash;

    @Column(name = "incident_id")
    private UUID incidentId;

    @Column(name = "question_text", nullable = false, columnDefinition = "TEXT")
    private String questionText;

    @Column(name = "language", nullable = false)
    private String language;

    @Column(name = "query_category", nullable = false)
    private String queryCategory;

    @Enumerated(EnumType.STRING)
    @Column(name = "urgency", nullable = false)
    private TicketUrgency urgency;

    @Column(name = "ai_attempted_answer", columnDefinition = "TEXT")
    private String aiAttemptedAnswer;

    @Enumerated(EnumType.STRING)
    @Column(name = "escalation_reason", nullable = false)
    private EscalationReason escalationReason;

    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false)
    private TicketStatus status;

    @Column(name = "assigned_operator_name")
    private String assignedOperatorName;

    @Column(name = "operator_response_text", columnDefinition = "TEXT")
    private String operatorResponseText;

    @Column(name = "verification_source")
    private String verificationSource;

    @Column(name = "valid_until")
    private Instant validUntil;

    @Column(name = "approved_by")
    private String approvedBy;

    @Column(name = "promoted_to_incident_knowledge", nullable = false)
    private boolean promotedToIncidentKnowledge;

    @Column(name = "sent_to_citizen_at")
    private Instant sentToCitizenAt;

    @Column(name = "closed_at")
    private Instant closedAt;

    @Column(name = "created_at", nullable = false)
    private Instant createdAt;

    @Column(name = "updated_at", nullable = false)
    private Instant updatedAt;

    public SupportTicket() {
    }

    public SupportTicket(UUID id, String ticketNumber, UUID conversationId, String citizenTokenHash,
                         UUID incidentId, String questionText, String language, String queryCategory,
                         TicketUrgency urgency, String aiAttemptedAnswer, EscalationReason escalationReason,
                         TicketStatus status) {
        this.id = id != null ? id : UUID.randomUUID();
        this.ticketNumber = ticketNumber;
        this.conversationId = conversationId;
        this.citizenTokenHash = citizenTokenHash;
        this.incidentId = incidentId;
        this.questionText = questionText;
        this.language = language != null ? language : "en";
        this.queryCategory = queryCategory != null ? queryCategory : "GENERAL";
        this.urgency = urgency != null ? urgency : TicketUrgency.MEDIUM;
        this.aiAttemptedAnswer = aiAttemptedAnswer;
        this.escalationReason = escalationReason != null ? escalationReason : EscalationReason.LOW_CONFIDENCE;
        this.status = status != null ? status : TicketStatus.OPEN;
        this.promotedToIncidentKnowledge = false;
        this.createdAt = Instant.now();
        this.updatedAt = Instant.now();
    }

    // Getters and Setters
    public UUID getId() { return id; }
    public void setId(UUID id) { this.id = id; }

    public String getTicketNumber() { return ticketNumber; }
    public void setTicketNumber(String ticketNumber) { this.ticketNumber = ticketNumber; }

    public UUID getConversationId() { return conversationId; }
    public void setConversationId(UUID conversationId) { this.conversationId = conversationId; }

    public String getCitizenTokenHash() { return citizenTokenHash; }
    public void setCitizenTokenHash(String citizenTokenHash) { this.citizenTokenHash = citizenTokenHash; }

    public UUID getIncidentId() { return incidentId; }
    public void setIncidentId(UUID incidentId) { this.incidentId = incidentId; }

    public String getQuestionText() { return questionText; }
    public void setQuestionText(String questionText) { this.questionText = questionText; }

    public String getLanguage() { return language; }
    public void setLanguage(String language) { this.language = language; }

    public String getQueryCategory() { return queryCategory; }
    public void setQueryCategory(String queryCategory) { this.queryCategory = queryCategory; }

    public TicketUrgency getUrgency() { return urgency; }
    public void setUrgency(TicketUrgency urgency) { this.urgency = urgency; }

    public String getAiAttemptedAnswer() { return aiAttemptedAnswer; }
    public void setAiAttemptedAnswer(String aiAttemptedAnswer) { this.aiAttemptedAnswer = aiAttemptedAnswer; }

    public EscalationReason getEscalationReason() { return escalationReason; }
    public void setEscalationReason(EscalationReason escalationReason) { this.escalationReason = escalationReason; }

    public TicketStatus getStatus() { return status; }
    public void setStatus(TicketStatus status) { this.status = status; }

    public String getAssignedOperatorName() { return assignedOperatorName; }
    public void setAssignedOperatorName(String assignedOperatorName) { this.assignedOperatorName = assignedOperatorName; }

    public String getOperatorResponseText() { return operatorResponseText; }
    public void setOperatorResponseText(String operatorResponseText) { this.operatorResponseText = operatorResponseText; }

    public String getVerificationSource() { return verificationSource; }
    public void setVerificationSource(String verificationSource) { this.verificationSource = verificationSource; }

    public Instant getValidUntil() { return validUntil; }
    public void setValidUntil(Instant validUntil) { this.validUntil = validUntil; }

    public String getApprovedBy() { return approvedBy; }
    public void setApprovedBy(String approvedBy) { this.approvedBy = approvedBy; }

    public boolean isPromotedToIncidentKnowledge() { return promotedToIncidentKnowledge; }
    public void setPromotedToIncidentKnowledge(boolean promotedToIncidentKnowledge) { this.promotedToIncidentKnowledge = promotedToIncidentKnowledge; }

    public Instant getSentToCitizenAt() { return sentToCitizenAt; }
    public void setSentToCitizenAt(Instant sentToCitizenAt) { this.sentToCitizenAt = sentToCitizenAt; }

    public Instant getClosedAt() { return closedAt; }
    public void setClosedAt(Instant closedAt) { this.closedAt = closedAt; }

    public Instant getCreatedAt() { return createdAt; }
    public void setCreatedAt(Instant createdAt) { this.createdAt = createdAt; }

    public Instant getUpdatedAt() { return updatedAt; }
    public void setUpdatedAt(Instant updatedAt) { this.updatedAt = updatedAt; }
}
