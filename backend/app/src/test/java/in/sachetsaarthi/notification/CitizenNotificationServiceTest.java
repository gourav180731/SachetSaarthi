package in.sachetsaarthi.notification;

import in.sachetsaarthi.notification.domain.CitizenNotification;
import in.sachetsaarthi.notification.domain.NotificationPriority;
import in.sachetsaarthi.notification.domain.NotificationType;
import in.sachetsaarthi.notification.domain.PushSubscriptionRequest;
import in.sachetsaarthi.notification.provider.MockWebPushProvider;
import in.sachetsaarthi.notification.service.CitizenNotificationService;
import in.sachetsaarthi.safety.domain.EmergencyCategory;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.time.Instant;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

class CitizenNotificationServiceTest {

    private CitizenNotificationService notificationService;
    private MockWebPushProvider mockWebPushProvider;

    @BeforeEach
    void setUp() {
        mockWebPushProvider = new MockWebPushProvider();
        notificationService = new CitizenNotificationService(mockWebPushProvider);
    }

    @Test
    @DisplayName("Publishing notification dispatches to registered Web Push subscribers")
    void testPublishAndPushDispatch() {
        notificationService.registerSubscription(new PushSubscriptionRequest(
                "https://fcm.googleapis.com/fcm/send/sample-endpoint",
                "key-123",
                "auth-456",
                "hi"
        ));

        CitizenNotification notification = new CitizenNotification(
                "NOTIF-001",
                NotificationType.NEW_ALERT,
                NotificationPriority.URGENT_LIFE_SAFETY,
                "🚨 बाढ़ चेतावनी",
                "नदी का जलस्तर बढ़ रहा है।",
                "ALERT-123",
                EmergencyCategory.FLOOD,
                Instant.now(),
                Instant.now().plusSeconds(3600),
                "hi"
        );

        notificationService.publishNotification(notification);

        assertThat(mockWebPushProvider.getDispatchCount()).isEqualTo(1);
        List<CitizenNotification> active = notificationService.getActiveNotifications("hi");
        assertThat(active).hasSize(1);
        assertThat(active.get(0).notificationId()).isEqualTo("NOTIF-001");
    }

    @Test
    @DisplayName("Unregistering subscription stops push dispatch")
    void testUnregisterSubscription() {
        String endpoint = "https://push.example.com/sub-1";
        notificationService.registerSubscription(new PushSubscriptionRequest(endpoint, "k", "a", "en"));
        assertThat(notificationService.getSubscriptionCount()).isEqualTo(1);

        notificationService.unregisterSubscription(endpoint);
        assertThat(notificationService.getSubscriptionCount()).isEqualTo(0);
    }

    @Test
    @DisplayName("createFromAlert sets URGENT_LIFE_SAFETY for severe/extreme alerts")
    void testCreateFromAlertUrgency() {
        CitizenNotification notif = notificationService.createFromAlert(
                "ALERT-FLOOD-99",
                "Severe Flash Flood Warning",
                "Evacuate low lying areas immediately",
                "SEVERE",
                EmergencyCategory.FLOOD,
                NotificationType.NEW_ALERT
        );

        assertThat(notif.priority()).isEqualTo(NotificationPriority.URGENT_LIFE_SAFETY);
        assertThat(notif.linkedAlertId()).isEqualTo("ALERT-FLOOD-99");
        assertThat(notif.title()).contains("Severe Flash Flood Warning");
    }

    @Test
    @DisplayName("Expired notifications are filtered out of active query")
    void testExpiredNotificationFiltering() {
        CitizenNotification expired = new CitizenNotification(
                "NOTIF-OLD",
                NotificationType.ALERT_CANCELLED,
                NotificationPriority.LOW,
                "Old Warning",
                "Expired alert body",
                "ALERT-OLD",
                EmergencyCategory.GENERAL_PUBLIC_SAFETY,
                Instant.now().minusSeconds(7200),
                Instant.now().minusSeconds(3600),
                "all"
        );
        notificationService.publishNotification(expired);

        List<CitizenNotification> active = notificationService.getActiveNotifications(null);
        assertThat(active).noneMatch(n -> n.notificationId().equals("NOTIF-OLD"));
    }
}
