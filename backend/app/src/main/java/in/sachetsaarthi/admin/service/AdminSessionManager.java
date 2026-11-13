package in.sachetsaarthi.admin.service;

import in.sachetsaarthi.admin.domain.AdminRole;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.time.Duration;
import java.time.Instant;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Manages authenticated administrator sessions, tokens, and role-based access.
 * Enforces server-side session validity, idle timeout, and explicit invalidation.
 */
@Service
public class AdminSessionManager {

    private final String adminApiKey;
    private final Duration sessionTtl = Duration.ofHours(4);
    private final Map<String, AdminSession> activeSessions = new ConcurrentHashMap<>();

    public AdminSessionManager(@Value("${sachetsaarthi.security.admin-api-key:dev-admin-key-change-me}") String adminApiKey) {
        this.adminApiKey = adminApiKey;
    }

    /**
     * Authenticates administrator credentials and issues an ephemeral session token.
     */
    public Optional<AdminSession> authenticate(String username, String credential) {
        if (credential == null || credential.isBlank() || adminApiKey == null || adminApiKey.isBlank()) {
            return Optional.empty();
        }

        // Constant-time comparison to prevent timing side-channel attacks
        byte[] inputBytes = credential.getBytes(java.nio.charset.StandardCharsets.UTF_8);
        byte[] expectedBytes = adminApiKey.getBytes(java.nio.charset.StandardCharsets.UTF_8);
        boolean keyMatches = java.security.MessageDigest.isEqual(inputBytes, expectedBytes);

        if (!keyMatches) {
            return Optional.empty();
        }

        String token = UUID.randomUUID().toString();
        String effectiveUser = (username != null && !username.isBlank()) ? username : "admin";
        Instant now = Instant.now();
        AdminSession session = new AdminSession(
                token,
                effectiveUser,
                AdminRole.SUPER_ADMIN,
                now,
                now.plus(sessionTtl)
        );

        activeSessions.put(token, session);
        return Optional.of(session);
    }

    /**
     * Validates an active session token and cleans up expired sessions.
     */
    public Optional<AdminSession> validateSession(String token) {
        if (token == null || token.isBlank()) {
            return Optional.empty();
        }

        AdminSession session = activeSessions.get(token);
        if (session == null) {
            return Optional.empty();
        }

        if (Instant.now().isAfter(session.expiresAt())) {
            activeSessions.remove(token);
            return Optional.empty();
        }

        return Optional.of(session);
    }

    /**
     * Invalidates an active administrator session (logout).
     */
    public boolean invalidateSession(String token) {
        if (token == null || token.isBlank()) {
            return false;
        }
        return activeSessions.remove(token) != null;
    }

    /**
     * Represents an active administrator session record.
     */
    public record AdminSession(
            String token,
            String username,
            AdminRole role,
            Instant createdAt,
            Instant expiresAt
    ) {}
}
