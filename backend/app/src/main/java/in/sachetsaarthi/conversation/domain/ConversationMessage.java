package in.sachetsaarthi.conversation.domain;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

import java.time.Instant;
import java.util.UUID;

/**
 * Individual message record in a conversation dialogue history.
 */
@Entity
@Table(name = "conversation_messages")
public class ConversationMessage {

    @Id
    @Column(name = "id", nullable = false, updatable = false)
    private UUID id;

    @Column(name = "conversation_id", nullable = false)
    private UUID conversationId;

    @Enumerated(EnumType.STRING)
    @Column(name = "message_role", nullable = false, length = 32)
    private MessageRole messageRole;

    @Column(name = "message_content", nullable = false, columnDefinition = "text")
    private String messageContent;

    @Column(name = "language", length = 16)
    private String language;

    @Column(name = "intent", length = 64)
    private String intent;

    @Column(name = "grounding_status", length = 32)
    private String groundingStatus;

    @Column(name = "sequence_number", nullable = false)
    private int sequenceNumber;

    @Column(name = "created_at", nullable = false, updatable = false)
    private Instant createdAt;

    @Column(name = "message_metadata", columnDefinition = "text")
    private String messageMetadata;

    public ConversationMessage() {
    }

    public ConversationMessage(UUID id, UUID conversationId, MessageRole messageRole,
                               String messageContent, String language, String intent,
                               String groundingStatus, int sequenceNumber, Instant createdAt,
                               String messageMetadata) {
        this.id = id != null ? id : UUID.randomUUID();
        this.conversationId = conversationId;
        this.messageRole = messageRole;
        this.messageContent = messageContent;
        this.language = language;
        this.intent = intent;
        this.groundingStatus = groundingStatus;
        this.sequenceNumber = sequenceNumber;
        this.createdAt = createdAt != null ? createdAt : Instant.now();
        this.messageMetadata = messageMetadata;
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

    public MessageRole getMessageRole() {
        return messageRole;
    }

    public void setMessageRole(MessageRole messageRole) {
        this.messageRole = messageRole;
    }

    public String getMessageContent() {
        return messageContent;
    }

    public void setMessageContent(String messageContent) {
        this.messageContent = messageContent;
    }

    public String getLanguage() {
        return language;
    }

    public void setLanguage(String language) {
        this.language = language;
    }

    public String getIntent() {
        return intent;
    }

    public void setIntent(String intent) {
        this.intent = intent;
    }

    public String getGroundingStatus() {
        return groundingStatus;
    }

    public void setGroundingStatus(String groundingStatus) {
        this.groundingStatus = groundingStatus;
    }

    public int getSequenceNumber() {
        return sequenceNumber;
    }

    public void setSequenceNumber(int sequenceNumber) {
        this.sequenceNumber = sequenceNumber;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(Instant createdAt) {
        this.createdAt = createdAt;
    }

    public String getMessageMetadata() {
        return messageMetadata;
    }

    public void setMessageMetadata(String messageMetadata) {
        this.messageMetadata = messageMetadata;
    }
}
