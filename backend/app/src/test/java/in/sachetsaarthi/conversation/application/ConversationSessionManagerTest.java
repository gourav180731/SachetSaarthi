package in.sachetsaarthi.conversation.application;

import in.sachetsaarthi.conversation.domain.ConversationSession;
import in.sachetsaarthi.conversation.domain.ConversationStatus;
import in.sachetsaarthi.conversation.exception.ConversationClosedException;
import in.sachetsaarthi.conversation.exception.ConversationExpiredException;
import in.sachetsaarthi.conversation.exception.ConversationNotFoundException;
import in.sachetsaarthi.conversation.exception.ConversationUnauthorizedException;
import in.sachetsaarthi.conversation.repository.ConversationContextRepository;
import in.sachetsaarthi.conversation.repository.ConversationMessageRepository;
import in.sachetsaarthi.conversation.repository.ConversationSessionRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;

import java.time.Duration;
import java.time.Instant;
import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class ConversationSessionManagerTest {

    private ConversationSessionRepository sessionRepository;
    private ConversationMessageRepository messageRepository;
    private ConversationContextRepository contextRepository;
    private ConversationOwnershipService ownershipService;
    private ConversationSessionManager sessionManager;

    @BeforeEach
    void setUp() {
        sessionRepository = Mockito.mock(ConversationSessionRepository.class);
        messageRepository = Mockito.mock(ConversationMessageRepository.class);
        contextRepository = Mockito.mock(ConversationContextRepository.class);
        ownershipService = new ConversationOwnershipService();
        sessionManager = new ConversationSessionManager(
                sessionRepository, messageRepository, contextRepository, ownershipService, 3600
        );
    }

    @Test
    @DisplayName("Creates new session with status ACTIVE and ownership token")
    void createsSessionSuccessfully() {
        when(sessionRepository.save(any(ConversationSession.class)))
                .thenAnswer(inv -> inv.getArgument(0));

        UUID alertId = UUID.randomUUID();
        ConversationSessionManager.SessionCreationResult result = sessionManager.createSession("hi", alertId, "meta");

        assertNotNull(result);
        assertNotNull(result.rawToken());
        assertEquals(64, result.rawToken().length());
        assertNotNull(result.session());
        assertEquals("hi", result.session().getPreferredLanguage());
        assertEquals(alertId, result.session().getLinkedAlertId());
        assertEquals(ConversationStatus.ACTIVE, result.session().getStatus());
    }

    @Test
    @DisplayName("Retrieves session and verifies ownership token")
    void retrievesAndVerifiesSession() {
        String token = ownershipService.generateToken();
        String hash = ownershipService.hashToken(token);
        UUID convId = UUID.randomUUID();

        ConversationSession session = new ConversationSession(
                convId, hash, null, "en", Instant.now(), Duration.ofHours(1), null
        );
        when(sessionRepository.findById(convId)).thenReturn(Optional.of(session));

        ConversationSession retrieved = sessionManager.getSessionAndVerify(convId, token);
        assertNotNull(retrieved);
        assertEquals(convId, retrieved.getId());
    }

    @Test
    @DisplayName("Throws ConversationNotFoundException when session does not exist")
    void throwsNotFoundForUnknownSession() {
        UUID convId = UUID.randomUUID();
        when(sessionRepository.findById(convId)).thenReturn(Optional.empty());

        assertThrows(ConversationNotFoundException.class,
                () -> sessionManager.getSessionAndVerify(convId, "sometoken"));
    }

    @Test
    @DisplayName("Throws ConversationUnauthorizedException when token is invalid")
    void throwsUnauthorizedForWrongToken() {
        String token = ownershipService.generateToken();
        String hash = ownershipService.hashToken(token);
        UUID convId = UUID.randomUUID();

        ConversationSession session = new ConversationSession(
                convId, hash, null, "en", Instant.now(), Duration.ofHours(1), null
        );
        when(sessionRepository.findById(convId)).thenReturn(Optional.of(session));

        assertThrows(ConversationUnauthorizedException.class,
                () -> sessionManager.getSessionAndVerify(convId, "wrongtoken"));
    }

    @Test
    @DisplayName("Throws ConversationExpiredException when session has expired")
    void throwsExpiredForPastExpiresAt() {
        String token = ownershipService.generateToken();
        String hash = ownershipService.hashToken(token);
        UUID convId = UUID.randomUUID();

        // Expired 10 minutes ago
        Instant past = Instant.now().minus(Duration.ofMinutes(10));
        ConversationSession session = new ConversationSession(
                convId, hash, null, "en", past.minus(Duration.ofHours(1)), Duration.ofMinutes(30), null
        );
        session.setExpiresAt(past);

        when(sessionRepository.findById(convId)).thenReturn(Optional.of(session));

        assertThrows(ConversationExpiredException.class,
                () -> sessionManager.getSessionAndVerify(convId, token));
    }

    @Test
    @DisplayName("Throws ConversationClosedException when sending message to closed session")
    void throwsClosedWhenSendingMessageToClosedSession() {
        String token = ownershipService.generateToken();
        String hash = ownershipService.hashToken(token);
        UUID convId = UUID.randomUUID();

        ConversationSession session = new ConversationSession(
                convId, hash, null, "en", Instant.now(), Duration.ofHours(1), null
        );
        session.setStatus(ConversationStatus.CLOSED);

        when(sessionRepository.findById(convId)).thenReturn(Optional.of(session));

        assertThrows(ConversationClosedException.class,
                () -> sessionManager.getSessionForMessage(convId, token));
    }

    @Test
    @DisplayName("Closes session successfully")
    void closesSession() {
        String token = ownershipService.generateToken();
        String hash = ownershipService.hashToken(token);
        UUID convId = UUID.randomUUID();

        ConversationSession session = new ConversationSession(
                convId, hash, null, "en", Instant.now(), Duration.ofHours(1), null
        );
        when(sessionRepository.findById(convId)).thenReturn(Optional.of(session));
        when(sessionRepository.save(any(ConversationSession.class))).thenAnswer(inv -> inv.getArgument(0));

        ConversationSession closed = sessionManager.closeSession(convId, token);
        assertEquals(ConversationStatus.CLOSED, closed.getStatus());
    }

    @Test
    @DisplayName("Updates conversation preferred language")
    void updatesLanguage() {
        String token = ownershipService.generateToken();
        String hash = ownershipService.hashToken(token);
        UUID convId = UUID.randomUUID();

        ConversationSession session = new ConversationSession(
                convId, hash, null, "en", Instant.now(), Duration.ofHours(1), null
        );
        when(sessionRepository.findById(convId)).thenReturn(Optional.of(session));
        when(sessionRepository.save(any(ConversationSession.class))).thenAnswer(inv -> inv.getArgument(0));

        ConversationSession updated = sessionManager.updateLanguage(convId, token, "mai");
        assertEquals("mai", updated.getPreferredLanguage());
    }

    @Test
    @DisplayName("Deletes session and cascades deletion of messages and contexts")
    void deletesSession() {
        String token = ownershipService.generateToken();
        String hash = ownershipService.hashToken(token);
        UUID convId = UUID.randomUUID();

        ConversationSession session = new ConversationSession(
                convId, hash, null, "en", Instant.now(), Duration.ofHours(1), null
        );
        when(sessionRepository.findById(convId)).thenReturn(Optional.of(session));

        sessionManager.deleteSession(convId, token);

        verify(messageRepository).deleteByConversationId(convId);
        verify(contextRepository).deleteByConversationId(convId);
        verify(sessionRepository).delete(session);
    }
}
