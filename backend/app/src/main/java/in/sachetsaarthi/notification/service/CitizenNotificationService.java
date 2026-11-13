package in.sachetsaarthi.notification.service;

import in.sachetsaarthi.notification.domain.CitizenNotification;
import in.sachetsaarthi.notification.domain.NotificationPriority;
import in.sachetsaarthi.notification.domain.NotificationType;
import in.sachetsaarthi.notification.domain.PushSubscriptionRequest;
import in.sachetsaarthi.notification.provider.WebPushProvider;
import in.sachetsaarthi.safety.domain.EmergencyCategory;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.CopyOnWriteArrayList;

/**
 * Service orchestrating emergency notifications, in-app alert streams, and Web Push dispatch.
 */
@Service
public class CitizenNotificationService {

    private static final Logger log = LoggerFactory.getLogger(CitizenNotificationService.class);

    private final List<CitizenNotification> notifications = new CopyOnWriteArrayList<>();
    private final Map<String, PushSubscriptionRequest> subscriptions = new ConcurrentHashMap<>();
    private final WebPushProvider webPushProvider;

    public CitizenNotificationService(WebPushProvider webPushProvider) {
        this.webPushProvider = webPushProvider;
    }

    public CitizenNotification publishNotification(CitizenNotification notification) {
        if (notification == null) {
            throw new IllegalArgumentException("Notification cannot be null");
        }
        notifications.add(0, notification);
        log.info("Published citizen notification: id={}, type={}, priority={}, title='{}'",
                notification.notificationId(), notification.type(), notification.priority(), notification.title());

        // Dispatch to all active Web Push subscriptions
        for (PushSubscriptionRequest sub : subscriptions.values()) {
            try {
                webPushProvider.sendNotification(sub, notification);
            } catch (Exception e) {
                log.warn("Failed to dispatch push notification to endpoint: {}", sub.endpoint(), e);
            }
        }
        return notification;
    }

    public List<CitizenNotification> getActiveNotifications(String language) {
        Instant now = Instant.now();
        List<CitizenNotification> active = new ArrayList<>();
        for (CitizenNotification n : notifications) {
            if (!n.isExpired(now)) {
                if (language == null || language.isBlank() || n.language().equalsIgnoreCase(language) || "all".equalsIgnoreCase(n.language())) {
                    active.add(n);
                }
            }
        }
        return active;
    }

    public void registerSubscription(PushSubscriptionRequest request) {
        if (request != null && request.endpoint() != null && !request.endpoint().isBlank()) {
            subscriptions.put(request.endpoint(), request);
            log.info("Registered Web Push subscription: endpoint={}", request.endpoint());
        }
    }

    public void unregisterSubscription(String endpoint) {
        if (endpoint != null) {
            subscriptions.remove(endpoint);
            log.info("Unregistered Web Push subscription: endpoint={}", endpoint);
        }
    }

    public int getSubscriptionCount() {
        return subscriptions.size();
    }

    public CitizenNotification createFromAlert(
            String alertId,
            String event,
            String headline,
            String severity,
            EmergencyCategory category,
            NotificationType type
    ) {
        NotificationPriority priority = "EXTREME".equalsIgnoreCase(severity) || "SEVERE".equalsIgnoreCase(severity)
                ? NotificationPriority.URGENT_LIFE_SAFETY
                : NotificationPriority.HIGH;

        String id = "NOTIF-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase();
        Instant now = Instant.now();
        Instant expires = now.plusSeconds(24 * 3600); // 24-hour default active life

        String title = "🚨 " + (event != null ? event : "Emergency Alert");
        String body = headline != null ? headline : "Official warning issued. Open SachetSaarthi for guidance.";

        CitizenNotification notification = new CitizenNotification(
                id,
                type != null ? type : NotificationType.NEW_ALERT,
                priority,
                title,
                body,
                alertId,
                category != null ? category : EmergencyCategory.GENERAL_PUBLIC_SAFETY,
                now,
                expires,
                "all"
        );
        return publishNotification(notification);
    }
}
