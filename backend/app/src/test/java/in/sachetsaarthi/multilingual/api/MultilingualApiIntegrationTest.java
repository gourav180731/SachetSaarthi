package in.sachetsaarthi.multilingual.api;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;

import java.util.Map;

import static org.hamcrest.Matchers.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class MultilingualApiIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    private final ObjectMapper objectMapper = new ObjectMapper().registerModule(new com.fasterxml.jackson.datatype.jsr310.JavaTimeModule());

    @Test
    @DisplayName("POST /api/v1/multilingual/detect returns language detection and script analysis")
    void detectsLanguage() throws Exception {
        Map<String, String> req = Map.of("text", "हमर घर में छोट बच्चा अछि।");

        mockMvc.perform(post("/api/v1/multilingual/detect")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(req)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.primaryLanguage").value("MAI"))
                .andExpect(jsonPath("$.script").value("DEVANAGARI"))
                .andExpect(jsonPath("$.confidence").isNumber());
    }

    @Test
    @DisplayName("POST /api/v1/multilingual/simplify converts technical terms into citizen language")
    void simplifiesTechnicalTerms() throws Exception {
        Map<String, String> req = Map.of("text", "Fluvial inundation is expected.", "language", "en");

        mockMvc.perform(post("/api/v1/multilingual/simplify")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(req)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.simplified").value("river flooding is expected."));
    }

    @Test
    @DisplayName("GET /api/v1/multilingual/evaluate executes benchmark suite and returns verified accuracy")
    void evaluatesBenchmark() throws Exception {
        mockMvc.perform(get("/api/v1/multilingual/evaluate"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.totalCases").value(greaterThanOrEqualTo(5)))
                .andExpect(jsonPath("$.languageAccuracyPercent").value(greaterThanOrEqualTo(80.0)))
                .andExpect(jsonPath("$.helplinePreservationVerified").value(true));
    }

    @Test
    @DisplayName("GET /api/v1/multilingual/languages returns supported Indian languages")
    void listsLanguages() throws Exception {
        mockMvc.perform(get("/api/v1/multilingual/languages"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(greaterThanOrEqualTo(3))))
                .andExpect(jsonPath("$[0].code").exists())
                .andExpect(jsonPath("$[0].nativeName").exists());
    }
}
