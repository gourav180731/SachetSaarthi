package in.sachetsaarthi.notification.domain;

import in.sachetsaarthi.safety.domain.EmergencyCategory;

import java.time.Instant;

/**
 * Encapsulates an emergency alert notification for active citizen sessions.
 */
public record CitizenNotification(
        String notificationId,
        NotificationType type,
        NotificationPriority priority,
        String title,
        String body,
        String linkedAlertId,
        EmergencyCategory category,
        Instant publishedAt,
        Instant expiresAt,
        String language
) {
    public boolean isExpired(Instant referenceTime) {
        if (expiresAt == null || referenceTime == null) {
            return false;
        }
        return referenceTime.isAfter(expiresAt);
    }
}
