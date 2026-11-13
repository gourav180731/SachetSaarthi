package in.sachetsaarthi.admin.api;

import in.sachetsaarthi.admin.service.AdminSessionManager;
import in.sachetsaarthi.admin.service.AdminSessionManager.AdminSession;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;
import java.util.Optional;

/**
 * Controller providing administrator login, session validation, and logout endpoints.
 */
@RestController
@RequestMapping("/api/v1/admin/auth")
@Tag(name = "Admin Authentication", description = "Administrator session authentication and token issuance")
public class AdminAuthController {

    private final AdminSessionManager sessionManager;

    public AdminAuthController(AdminSessionManager sessionManager) {
        this.sessionManager = sessionManager;
    }

    @PostMapping("/login")
    @Operation(summary = "Authenticate administrator and issue session token")
    public ResponseEntity<Map<String, Object>> login(@RequestBody Map<String, String> credentials) {
        String username = credentials.get("username");
        String password = credentials.get("password");
        String apiKey = credentials.get("apiKey");

        String credential = (password != null && !password.isBlank()) ? password : apiKey;
        Optional<AdminSession> sessionOpt = sessionManager.authenticate(username, credential);

        if (sessionOpt.isEmpty()) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(Map.of(
                    "authenticated", false,
                    "error", "Invalid administrator credentials"
            ));
        }

        AdminSession session = sessionOpt.get();
        return ResponseEntity.ok(Map.of(
                "authenticated", true,
                "token", session.token(),
                "username", session.username(),
                "role", session.role().name(),
                "expiresAt", session.expiresAt().toString()
        ));
    }

    @PostMapping("/logout")
    @Operation(summary = "Invalidate administrator session")
    public ResponseEntity<Map<String, Object>> logout(
            @RequestHeader(value = "X-Admin-Api-Key", required = false) String apiKeyHeader,
            @RequestHeader(value = "X-Admin-Session-Token", required = false) String sessionTokenHeader,
            @RequestHeader(value = "Authorization", required = false) String authHeader,
            @RequestBody(required = false) Map<String, String> body
    ) {
        String token = resolveToken(apiKeyHeader, sessionTokenHeader, authHeader);
        if (token == null && body != null) {
            token = body.get("token");
        }

        boolean removed = sessionManager.invalidateSession(token);
        return ResponseEntity.ok(Map.of(
                "authenticated", false,
                "status", removed ? "LOGGED_OUT" : "SESSION_NOT_FOUND"
        ));
    }

    @GetMapping("/status")
    @Operation(summary = "Check administrator session validity")
    public ResponseEntity<Map<String, Object>> status(
            @RequestHeader(value = "X-Admin-Api-Key", required = false) String apiKeyHeader,
            @RequestHeader(value = "X-Admin-Session-Token", required = false) String sessionTokenHeader,
            @RequestHeader(value = "Authorization", required = false) String authHeader
    ) {
        String token = resolveToken(apiKeyHeader, sessionTokenHeader, authHeader);
        Optional<AdminSession> sessionOpt = sessionManager.validateSession(token);
        if (sessionOpt.isEmpty()) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(Map.of(
                    "authenticated", false
            ));
        }

        AdminSession session = sessionOpt.get();
        return ResponseEntity.ok(Map.of(
                "authenticated", true,
                "username", session.username(),
                "role", session.role().name(),
                "expiresAt", session.expiresAt().toString()
        ));
    }

    private String resolveToken(String apiKeyHeader, String sessionTokenHeader, String authHeader) {
        if (apiKeyHeader != null && !apiKeyHeader.isBlank()) {
            return apiKeyHeader.trim();
        }
        if (sessionTokenHeader != null && !sessionTokenHeader.isBlank()) {
            return sessionTokenHeader.trim();
        }
        if (authHeader != null && authHeader.regionMatches(true, 0, "Bearer ", 0, 7)) {
            return authHeader.substring(7).trim();
        }
        return null;
    }
}
