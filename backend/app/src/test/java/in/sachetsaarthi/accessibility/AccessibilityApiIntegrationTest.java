package in.sachetsaarthi.accessibility;

import com.fasterxml.jackson.databind.ObjectMapper;
import in.sachetsaarthi.accessibility.service.AccessibilityService;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;

import java.util.Map;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class AccessibilityApiIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    private final ObjectMapper objectMapper = new ObjectMapper();

    @Test
    @DisplayName("POST /api/v1/accessibility/evaluate returns readability and compliance")
    void testEvaluateEndpoint() throws Exception {
        Map<String, String> payload = Map.of(
                "text", "Turn off main electricity switch. Move to high ground immediately."
        );

        mockMvc.perform(post("/api/v1/accessibility/evaluate")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(payload)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.screenReaderSafe").value(true))
                .andExpect(jsonPath("$.simplifiedText").isNotEmpty());
    }

    @Test
    @DisplayName("GET /api/v1/accessibility/standards returns WCAG 2.1 AA checklist")
    void testStandardsEndpoint() throws Exception {
        mockMvc.perform(get("/api/v1/accessibility/standards"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$").isArray())
                .andExpect(jsonPath("$[0].principle").isNotEmpty())
                .andExpect(jsonPath("$[0].status").value("PASSED"));
    }
}
