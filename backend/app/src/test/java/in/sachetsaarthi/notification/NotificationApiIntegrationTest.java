package in.sachetsaarthi.notification;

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
class NotificationApiIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    private final ObjectMapper objectMapper = new ObjectMapper();

    @Test
    @DisplayName("POST /api/v1/notifications/subscribe registers push subscription")
    void testSubscribeEndpoint() throws Exception {
        Map<String, String> payload = Map.of(
                "endpoint", "https://push.browser.com/sub/12345",
                "p256dhKey", "key-mock",
                "authSecret", "secret-mock",
                "preferredLanguage", "hi"
        );

        mockMvc.perform(post("/api/v1/notifications/subscribe")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(payload)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("SUBSCRIBED"))
                .andExpect(jsonPath("$.totalSubscribers").isNumber());
    }

    @Test
    @DisplayName("POST /api/v1/notifications/broadcast publishes emergency advisory")
    void testBroadcastEndpoint() throws Exception {
        Map<String, String> payload = Map.of(
                "title", "🚨 चक्रवात सूचना",
                "body", "तटीय क्षेत्रों के निवासी सुरक्षित आश्रयों में शरण लें।",
                "category", "CYCLONE",
                "priority", "URGENT_LIFE_SAFETY",
                "language", "hi"
        );

        mockMvc.perform(post("/api/v1/notifications/broadcast")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(payload)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.notificationId").isNotEmpty())
                .andExpect(jsonPath("$.category").value("CYCLONE"))
                .andExpect(jsonPath("$.priority").value("URGENT_LIFE_SAFETY"));
    }

    @Test
    @DisplayName("GET /api/v1/notifications/active returns active notifications list")
    void testGetActiveNotifications() throws Exception {
        mockMvc.perform(get("/api/v1/notifications/active"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$").isArray());
    }

    @Test
    @DisplayName("POST /api/v1/notifications/unsubscribe unregisters push subscription")
    void testUnsubscribeEndpoint() throws Exception {
        Map<String, String> payload = Map.of(
                "endpoint", "https://push.browser.com/sub/12345"
        );

        mockMvc.perform(post("/api/v1/notifications/unsubscribe")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(payload)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("UNSUBSCRIBED"));
    }
}
