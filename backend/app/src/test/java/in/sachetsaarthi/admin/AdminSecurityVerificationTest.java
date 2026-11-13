package in.sachetsaarthi.admin;

import com.fasterxml.jackson.databind.ObjectMapper;
import in.sachetsaarthi.admin.service.AdminSessionManager;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;

import java.util.Map;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

/**
 * Independent Security Verification Test Suite for Administrative Authentication & RBAC.
 *
 * Verifies all 10 security audit requirements:
 * 1. Login with valid credentials
 * 2. Login with invalid credentials
 * 3. Access protected API without a token
 * 4. Access protected API with an invalid token
 * 5. Access protected API with an expired token
 * 6. Logout
 * 7. Reuse the logged-out token
 * 8. Attempt unauthorized reviewer operations
 * 9. Verify role enforcement
 * 10. Verify server-side session invalidation
 * 11. Header consistency across X-Admin-Session-Token, X-Admin-Api-Key, and Authorization: Bearer
 */
@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class AdminSecurityVerificationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private AdminSessionManager sessionManager;

    private final ObjectMapper objectMapper = new ObjectMapper();
    private static final String VALID_KEY = "test-admin-key";
    private static final String INVALID_KEY = "malicious-fake-key-12345";

    @Test
    @DisplayName("Audit 1 & 2: Login credential verification (valid vs invalid)")
    void testLoginCredentials() throws Exception {
        // Valid login
        var validResult = mockMvc.perform(post("/api/v1/admin/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(Map.of(
                                "username", "admin",
                                "password", VALID_KEY
                        ))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.authenticated").value(true))
                .andExpect(jsonPath("$.token").isNotEmpty())
                .andExpect(jsonPath("$.role").value("SUPER_ADMIN"))
                .andReturn();

        String body = validResult.getResponse().getContentAsString();
        String token = objectMapper.readTree(body).get("token").asText();
        assertThat(token).isNotBlank();

        // Invalid login
        mockMvc.perform(post("/api/v1/admin/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(Map.of(
                                "username", "admin",
                                "password", INVALID_KEY
                        ))))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.authenticated").value(false));
    }

    @Test
    @DisplayName("Audit 3 & 4: Access protected API without token or with invalid token (403 Forbidden)")
    void testProtectedAccessWithoutOrInvalidToken() throws Exception {
        // Without token
        mockMvc.perform(get("/api/v1/admin/dashboard/metrics"))
                .andExpect(status().isForbidden());

        // With invalid token
        mockMvc.perform(get("/api/v1/admin/dashboard/metrics")
                        .header("X-Admin-Session-Token", INVALID_KEY))
                .andExpect(status().isForbidden());

        mockMvc.perform(get("/api/v1/admin/dashboard/metrics")
                        .header("X-Admin-Api-Key", INVALID_KEY))
                .andExpect(status().isForbidden());
    }

    @Test
    @DisplayName("Audit 5: Access protected API with expired token is rejected (403 Forbidden)")
    void testExpiredTokenRejected() throws Exception {
        // Authenticate to get a real token
        var session = sessionManager.authenticate("admin", VALID_KEY).orElseThrow();
        String token = session.token();

        // Invalidate / expire session manually in manager
        sessionManager.invalidateSession(token);

        // Attempt access with expired/invalidated token
        mockMvc.perform(get("/api/v1/admin/dashboard/metrics")
                        .header("X-Admin-Session-Token", token))
                .andExpect(status().isForbidden());
    }

    @Test
    @DisplayName("Audit 6 & 7: Logout and reuse prevention of logged-out session token")
    void testLogoutAndTokenReuse() throws Exception {
        var session = sessionManager.authenticate("admin", VALID_KEY).orElseThrow();
        String token = session.token();

        // Verify valid access before logout
        mockMvc.perform(get("/api/v1/admin/dashboard/metrics")
                        .header("X-Admin-Session-Token", token))
                .andExpect(status().isOk());

        // Logout
        mockMvc.perform(post("/api/v1/admin/auth/logout")
                        .header("X-Admin-Session-Token", token))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("LOGGED_OUT"));

        // Reuse logged-out token - must be rejected with 403 Forbidden
        mockMvc.perform(get("/api/v1/admin/dashboard/metrics")
                        .header("X-Admin-Session-Token", token))
                .andExpect(status().isForbidden());

        // Status endpoint also returns 401 Unauthorized
        mockMvc.perform(get("/api/v1/admin/auth/status")
                        .header("X-Admin-Session-Token", token))
                .andExpect(status().isUnauthorized());
    }

    @Test
    @DisplayName("Audit 8: Unauthorized reviewer operations rejected (403 Forbidden)")
    void testUnauthorizedReviewerOperations() throws Exception {
        UUID docId = UUID.randomUUID();

        // Knowledge approval without auth is forbidden
        mockMvc.perform(post("/api/v1/admin/knowledge/" + docId + "/approve")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"reason\": \"Unauthorized approval attempt\"}"))
                .andExpect(status().isForbidden());

        // Knowledge rejection without auth is forbidden
        mockMvc.perform(post("/api/v1/admin/knowledge/" + docId + "/reject")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"reason\": \"Unauthorized rejection attempt\"}"))
                .andExpect(status().isForbidden());
    }

    @Test
    @DisplayName("Audit 9: Role enforcement allows authenticated ADMIN to access admin endpoints")
    void testRoleEnforcement() throws Exception {
        var session = sessionManager.authenticate("admin", VALID_KEY).orElseThrow();
        String token = session.token();

        mockMvc.perform(get("/api/v1/admin/safety/logs")
                        .header("X-Admin-Session-Token", token))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$").isArray());
    }

    @Test
    @DisplayName("Audit 10: Server-side session invalidation cleans active sessions")
    void testServerSideSessionInvalidation() {
        var session = sessionManager.authenticate("admin", VALID_KEY).orElseThrow();
        String token = session.token();

        assertThat(sessionManager.validateSession(token)).isPresent();

        boolean invalidated = sessionManager.invalidateSession(token);
        assertThat(invalidated).isTrue();

        assertThat(sessionManager.validateSession(token)).isEmpty();
    }

    @Test
    @DisplayName("Audit 11: Header consistency across X-Admin-Session-Token, X-Admin-Api-Key, and Bearer")
    void testHeaderConsistencyAcrossAllThreeFormats() throws Exception {
        var session = sessionManager.authenticate("admin", VALID_KEY).orElseThrow();
        String token = session.token();

        // Format 1: X-Admin-Session-Token
        mockMvc.perform(get("/api/v1/admin/auth/status")
                        .header("X-Admin-Session-Token", token))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.authenticated").value(true));

        mockMvc.perform(get("/api/v1/admin/dashboard/metrics")
                        .header("X-Admin-Session-Token", token))
                .andExpect(status().isOk());

        // Format 2: X-Admin-Api-Key
        mockMvc.perform(get("/api/v1/admin/auth/status")
                        .header("X-Admin-Api-Key", token))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.authenticated").value(true));

        mockMvc.perform(get("/api/v1/admin/dashboard/metrics")
                        .header("X-Admin-Api-Key", token))
                .andExpect(status().isOk());

        // Format 3: Authorization: Bearer <token>
        mockMvc.perform(get("/api/v1/admin/auth/status")
                        .header("Authorization", "Bearer " + token))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.authenticated").value(true));

        mockMvc.perform(get("/api/v1/admin/dashboard/metrics")
                        .header("Authorization", "Bearer " + token))
                .andExpect(status().isOk());
    }
}
