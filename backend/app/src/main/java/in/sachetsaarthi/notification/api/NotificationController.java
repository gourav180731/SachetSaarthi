package in.sachetsaarthi.notification.api;

import in.sachetsaarthi.notification.domain.CitizenNotification;
import in.sachetsaarthi.notification.domain.NotificationPriority;
import in.sachetsaarthi.notification.domain.NotificationType;
import in.sachetsaarthi.notification.domain.PushSubscriptionRequest;
import in.sachetsaarthi.notification.service.CitizenNotificationService;
import in.sachetsaarthi.safety.domain.EmergencyCategory;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.time.Instant;
import java.util.List;
import java.util.Map;
import java.util.UUID;

/**
 * REST controller for citizen alert synchronization and Web Push subscription management.
 */
@RestController
@RequestMapping("/api/v1/notifications")
public class NotificationController {

    private final CitizenNotificationService notificationService;

    public NotificationController(CitizenNotificationService notificationService) {
        this.notificationService = notificationService;
    }

    @GetMapping("/active")
    public ResponseEntity<List<CitizenNotification>> getActiveNotifications(
            @RequestParam(required = false) String lang
    ) {
        return ResponseEntity.ok(notificationService.getActiveNotifications(lang));
    }

    @PostMapping("/subscribe")
    public ResponseEntity<Map<String, Object>> subscribe(@RequestBody PushSubscriptionRequest request) {
        notificationService.registerSubscription(request);
        return ResponseEntity.ok(Map.of(
                "status", "SUBSCRIBED",
                "registeredAt", Instant.now().toString(),
                "totalSubscribers", notificationService.getSubscriptionCount()
        ));
    }

    @PostMapping("/unsubscribe")
    public ResponseEntity<Map<String, Object>> unsubscribe(@RequestBody Map<String, String> payload) {
        String endpoint = payload.get("endpoint");
        notificationService.unregisterSubscription(endpoint);
        return ResponseEntity.ok(Map.of(
                "status", "UNSUBSCRIBED",
                "totalSubscribers", notificationService.getSubscriptionCount()
        ));
    }

    @PostMapping("/broadcast")
    public ResponseEntity<CitizenNotification> broadcastAdvisory(@RequestBody Map<String, String> payload) {
        String title = payload.getOrDefault("title", "Official Advisory");
        String body = payload.getOrDefault("body", "Safety guidelines have been updated.");
        String categoryStr = payload.getOrDefault("category", "GENERAL_PUBLIC_SAFETY");
        String priorityStr = payload.getOrDefault("priority", "HIGH");
        String lang = payload.getOrDefault("language", "all");

        EmergencyCategory category;
        try {
            category = EmergencyCategory.valueOf(categoryStr);
        } catch (Exception e) {
            category = EmergencyCategory.GENERAL_PUBLIC_SAFETY;
        }

        NotificationPriority priority;
        try {
            priority = NotificationPriority.valueOf(priorityStr);
        } catch (Exception e) {
            priority = NotificationPriority.HIGH;
        }

        CitizenNotification notification = new CitizenNotification(
                "NOTIF-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase(),
                NotificationType.SAFETY_ADVISORY,
                priority,
                title,
                body,
                null,
                category,
                Instant.now(),
                Instant.now().plusSeconds(24 * 3600),
                lang
        );

        CitizenNotification published = notificationService.publishNotification(notification);
        return ResponseEntity.ok(published);
    }
}
