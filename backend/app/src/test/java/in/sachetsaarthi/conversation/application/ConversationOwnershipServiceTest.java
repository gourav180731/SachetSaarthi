package in.sachetsaarthi.conversation.application;

import in.sachetsaarthi.conversation.domain.ConversationSession;
import in.sachetsaarthi.conversation.exception.ConversationUnauthorizedException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.time.Duration;
import java.time.Instant;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;

class ConversationOwnershipServiceTest {

    private ConversationOwnershipService service;

    @BeforeEach
    void setUp() {
        service = new ConversationOwnershipService();
    }

    @Test
    @DisplayName("Generates 256-bit random hex token (64 characters)")
    void generatesValidToken() {
        String token = service.generateToken();
        assertNotNull(token);
        assertEquals(64, token.length());
        // Verify hex format
        assertDoesNotThrow(() -> java.util.HexFormat.of().parseHex(token));
    }

    @Test
    @DisplayName("Hashes raw token with SHA-256")
    void hashesTokenDeterministically() {
        String token = "0123456789abcdef0123456789abcdef0123456789abcdef0123456789abcdef";
        String hash1 = service.hashToken(token);
        String hash2 = service.hashToken(token);
        assertEquals(hash1, hash2);
        assertEquals(64, hash1.length());
        assertFalse(hash1.equals(token));
    }

    @Test
    @DisplayName("Verifies matching ownership token successfully")
    void verifiesValidOwnership() {
        String rawToken = service.generateToken();
        String hash = service.hashToken(rawToken);

        ConversationSession session = new ConversationSession(
                UUID.randomUUID(), hash, null, "en", Instant.now(), Duration.ofHours(1), null
        );

        assertDoesNotThrow(() -> service.verifyOwnership(session, rawToken));
    }

    @Test
    @DisplayName("Rejects mismatched or wrong token with ConversationUnauthorizedException")
    void rejectsInvalidToken() {
        String rawToken = service.generateToken();
        String wrongToken = service.generateToken();
        String hash = service.hashToken(rawToken);

        ConversationSession session = new ConversationSession(
                UUID.randomUUID(), hash, null, "en", Instant.now(), Duration.ofHours(1), null
        );

        assertThrows(ConversationUnauthorizedException.class,
                () -> service.verifyOwnership(session, wrongToken));
    }

    @Test
    @DisplayName("Rejects null or blank token with ConversationUnauthorizedException")
    void rejectsNullOrBlankToken() {
        ConversationSession session = new ConversationSession(
                UUID.randomUUID(), "somehash", null, "en", Instant.now(), Duration.ofHours(1), null
        );

        assertThrows(ConversationUnauthorizedException.class, () -> service.verifyOwnership(session, null));
        assertThrows(ConversationUnauthorizedException.class, () -> service.verifyOwnership(session, ""));
        assertThrows(ConversationUnauthorizedException.class, () -> service.verifyOwnership(session, "   "));
    }
}
