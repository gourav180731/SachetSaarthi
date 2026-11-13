package in.sachetsaarthi.admin;

import in.sachetsaarthi.admin.service.AdminDashboardService;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class AdminApiIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    private static final String ADMIN_KEY = "test-admin-key";

    @Test
    @DisplayName("GET /api/v1/admin/dashboard/metrics returns operational health and counts with admin key")
    void testGetMetricsEndpoint() throws Exception {
        mockMvc.perform(get("/api/v1/admin/dashboard/metrics")
                        .header("X-Admin-Api-Key", ADMIN_KEY))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.systemHealthStatus").isNotEmpty())
                .andExpect(jsonPath("$.totalAlerts").isNumber())
                .andExpect(jsonPath("$.totalSafetyEvaluations").isNumber());
    }

    @Test
    @DisplayName("GET /api/v1/admin/dashboard/metrics without credentials is rejected with 403 Forbidden")
    void testUnauthorizedMetricsRejected() throws Exception {
        mockMvc.perform(get("/api/v1/admin/dashboard/metrics"))
                .andExpect(status().isForbidden());
    }

    @Test
    @DisplayName("GET /api/v1/admin/safety/logs returns intercepted safety violations with admin key")
    void testGetSafetyLogsEndpoint() throws Exception {
        mockMvc.perform(get("/api/v1/admin/safety/logs")
                        .header("X-Admin-Api-Key", ADMIN_KEY))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$").isArray());
    }

    @Test
    @DisplayName("GET /api/v1/admin/knowledge/pending returns pending review documents with admin key")
    void testGetPendingKnowledgeEndpoint() throws Exception {
        mockMvc.perform(get("/api/v1/admin/knowledge/pending")
                        .header("X-Admin-Api-Key", ADMIN_KEY))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$").isArray());
    }
}
