package in.sachetsaarthi.conversation.application;

import in.sachetsaarthi.conversation.domain.ConversationSession;
import in.sachetsaarthi.conversation.exception.ConversationUnauthorizedException;
import org.springframework.stereotype.Service;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.security.SecureRandom;
import java.util.HexFormat;

/**
 * Manages high-entropy cryptographic ownership tokens for conversation sessions.
 * Guarantees privacy and prevents session enumeration / unauthorized access.
 */
@Service
public class ConversationOwnershipService {

    public static final String TOKEN_HEADER = "X-Conversation-Token";

    private final SecureRandom secureRandom = new SecureRandom();

    /**
     * Generates a cryptographically strong 256-bit random hex token.
     */
    public String generateToken() {
        byte[] bytes = new byte[32];
        secureRandom.nextBytes(bytes);
        return HexFormat.of().formatHex(bytes);
    }

    /**
     * Computes the SHA-256 hash of a raw token for secure database storage.
     */
    public String hashToken(String rawToken) {
        if (rawToken == null || rawToken.isBlank()) {
            throw new ConversationUnauthorizedException("Missing conversation authorization token");
        }
        try {
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            byte[] hashBytes = digest.digest(rawToken.trim().getBytes(StandardCharsets.UTF_8));
            return HexFormat.of().formatHex(hashBytes);
        } catch (NoSuchAlgorithmException e) {
            throw new IllegalStateException("SHA-256 algorithm not available", e);
        }
    }

    /**
     * Verifies that the supplied raw token matches the session's stored hash in constant time.
     */
    public void verifyOwnership(ConversationSession session, String rawToken) {
        if (session == null) {
            throw new IllegalArgumentException("Session cannot be null");
        }
        if (rawToken == null || rawToken.isBlank()) {
            throw new ConversationUnauthorizedException("Missing conversation authorization token (header: " + TOKEN_HEADER + ")");
        }

        String computedHash = hashToken(rawToken);
        byte[] expected = session.getOwnerTokenHash().getBytes(StandardCharsets.UTF_8);
        byte[] actual = computedHash.getBytes(StandardCharsets.UTF_8);

        if (!MessageDigest.isEqual(expected, actual)) {
            throw new ConversationUnauthorizedException("Invalid conversation authorization token for session: " + session.getId());
        }
    }
}
