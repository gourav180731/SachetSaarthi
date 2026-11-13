package in.sachetsaarthi.frontend;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class CitizenPwaStaticAssetTest {

    @Autowired
    private MockMvc mockMvc;

    @Test
    @DisplayName("GET /index.html serves the Citizen PWA application")
    void servesCitizenIndex() throws Exception {
        mockMvc.perform(get("/index.html"))
                .andExpect(status().isOk())
                .andExpect(content().contentTypeCompatibleWith("text/html"))
                .andExpect(content().string(org.hamcrest.Matchers.containsString("SachetSaarthi")))
                .andExpect(content().string(org.hamcrest.Matchers.containsString("btn-mic")));
    }

    @Test
    @DisplayName("GET /manifest.json serves valid Web App Manifest")
    void servesManifest() throws Exception {
        mockMvc.perform(get("/manifest.json"))
                .andExpect(status().isOk())
                .andExpect(content().string(org.hamcrest.Matchers.containsString("SachetSaarthi")));
    }

    @Test
    @DisplayName("GET /sw.js serves Service Worker script")
    void servesServiceWorker() throws Exception {
        mockMvc.perform(get("/sw.js"))
                .andExpect(status().isOk())
                .andExpect(content().string(org.hamcrest.Matchers.containsString("sachetsaarthi-v2")));
    }

    @Test
    @DisplayName("GET /admin/index.html serves Operations Console shell")
    void servesAdminConsole() throws Exception {
        mockMvc.perform(get("/admin/index.html"))
                .andExpect(status().isOk())
                .andExpect(content().contentTypeCompatibleWith("text/html"))
                .andExpect(content().string(org.hamcrest.Matchers.containsString("Operations Console Login")));
    }

    @Test
    @DisplayName("GET /offline.html serves Offline assistance shell")
    void servesOfflineShell() throws Exception {
        mockMvc.perform(get("/offline.html"))
                .andExpect(status().isOk())
                .andExpect(content().string(org.hamcrest.Matchers.containsString("OFFLINE")))
                .andExpect(content().string(org.hamcrest.Matchers.containsString("Internet Offline")));
    }
}
