package in.sachetsaarthi.conversation.application;

import in.sachetsaarthi.conversation.domain.ConversationSession;
import in.sachetsaarthi.conversation.domain.ConversationStatus;
import in.sachetsaarthi.conversation.exception.ConversationClosedException;
import in.sachetsaarthi.conversation.exception.ConversationExpiredException;
import in.sachetsaarthi.conversation.exception.ConversationNotFoundException;
import in.sachetsaarthi.conversation.repository.ConversationContextRepository;
import in.sachetsaarthi.conversation.repository.ConversationMessageRepository;
import in.sachetsaarthi.conversation.repository.ConversationSessionRepository;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Duration;
import java.time.Instant;
import java.util.UUID;

/**
 * Manages the lifecycle of persistent conversation sessions.
 */
@Service
public class ConversationSessionManager {

    private final ConversationSessionRepository sessionRepository;
    private final ConversationMessageRepository messageRepository;
    private final ConversationContextRepository contextRepository;
    private final ConversationOwnershipService ownershipService;
    private final Duration sessionTtl;

    public ConversationSessionManager(
            ConversationSessionRepository sessionRepository,
            ConversationMessageRepository messageRepository,
            ConversationContextRepository contextRepository,
            ConversationOwnershipService ownershipService,
            @Value("${sachetsaarthi.conversation.session-ttl-seconds:7200}") long ttlSeconds) {
        this.sessionRepository = sessionRepository;
        this.messageRepository = messageRepository;
        this.contextRepository = contextRepository;
        this.ownershipService = ownershipService;
        this.sessionTtl = Duration.ofSeconds(ttlSeconds);
    }

    public record SessionCreationResult(ConversationSession session, String rawToken) {}

    @Transactional
    public SessionCreationResult createSession(String preferredLanguage, UUID linkedAlertId, String metadata) {
        String rawToken = ownershipService.generateToken();
        String tokenHash = ownershipService.hashToken(rawToken);

        Instant now = Instant.now();
        ConversationSession session = new ConversationSession(
                UUID.randomUUID(),
                tokenHash,
                linkedAlertId,
                preferredLanguage != null && !preferredLanguage.isBlank() ? preferredLanguage.trim().toLowerCase() : "en",
                now,
                sessionTtl,
                metadata
        );

        ConversationSession saved = sessionRepository.save(session);
        return new SessionCreationResult(saved, rawToken);
    }

    @Transactional(readOnly = true)
    public ConversationSession getSessionAndVerify(UUID conversationId, String rawToken) {
        ConversationSession session = sessionRepository.findById(conversationId)
                .orElseThrow(() -> new ConversationNotFoundException(conversationId));

        ownershipService.verifyOwnership(session, rawToken);

        Instant now = Instant.now();
        if (session.isExpired(now)) {
            throw new ConversationExpiredException(conversationId);
        }

        return session;
    }

    @Transactional
    public ConversationSession getSessionForMessage(UUID conversationId, String rawToken) {
        ConversationSession session = getSessionAndVerify(conversationId, rawToken);

        if (session.getStatus() == ConversationStatus.CLOSED) {
            throw new ConversationClosedException(conversationId);
        }

        Instant now = Instant.now();
        session.touch(now, sessionTtl);
        return sessionRepository.save(session);
    }

    @Transactional
    public ConversationSession closeSession(UUID conversationId, String rawToken) {
        ConversationSession session = getSessionAndVerify(conversationId, rawToken);
        session.close(Instant.now());
        return sessionRepository.save(session);
    }

    @Transactional
    public ConversationSession updateLanguage(UUID conversationId, String rawToken, String newLanguage) {
        ConversationSession session = getSessionForMessage(conversationId, rawToken);
        if (newLanguage != null && !newLanguage.isBlank()) {
            session.setPreferredLanguage(newLanguage.trim().toLowerCase());
            session.setUpdatedAt(Instant.now());
        }
        return sessionRepository.save(session);
    }

    @Transactional
    public void deleteSession(UUID conversationId, String rawToken) {
        ConversationSession session = getSessionAndVerify(conversationId, rawToken);
        messageRepository.deleteByConversationId(conversationId);
        contextRepository.deleteByConversationId(conversationId);
        sessionRepository.delete(session);
    }
}
