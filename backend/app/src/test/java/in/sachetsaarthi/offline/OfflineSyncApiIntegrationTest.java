package in.sachetsaarthi.offline;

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

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class OfflineSyncApiIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    private final ObjectMapper objectMapper = new ObjectMapper();

    @Test
    @DisplayName("GET /api/v1/offline/manifest returns list of packs")
    void testGetManifest() throws Exception {
        mockMvc.perform(get("/api/v1/offline/manifest"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.manifestVersion").value("1.0.0"))
                .andExpect(jsonPath("$.packs").isArray())
                .andExpect(jsonPath("$.packs[0].packId").isNotEmpty());
    }

    @Test
    @DisplayName("GET /api/v1/offline/packs/{packId} returns pack details")
    void testGetPack() throws Exception {
        mockMvc.perform(get("/api/v1/offline/packs/PACK-FLOOD-V1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.packId").value("PACK-FLOOD-V1"))
                .andExpect(jsonPath("$.category").value("FLOOD"))
                .andExpect(jsonPath("$.rules").isArray())
                .andExpect(jsonPath("$.emergencyContacts['National Emergency']").value("112"));
    }

    @Test
    @DisplayName("GET /api/v1/offline/packs/{packId} returns 404 for missing pack")
    void testGetPackNotFound() throws Exception {
        mockMvc.perform(get("/api/v1/offline/packs/PACK-NONEXISTENT"))
                .andExpect(status().isNotFound());
    }

    @Test
    @DisplayName("POST /api/v1/offline/verify verifies client pack status")
    void testVerifyPack() throws Exception {
        Map<String, String> payload = Map.of(
                "packId", "PACK-FLOOD-V1",
                "checksum", "invalid-hash",
                "downloadedAt", "2026-01-01T00:00:00Z"
        );

        mockMvc.perform(post("/api/v1/offline/verify")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(payload)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("CHECKSUM_MISMATCH"));
    }
}
