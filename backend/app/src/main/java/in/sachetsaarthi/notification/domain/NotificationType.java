package in.sachetsaarthi.notification.domain;

/**
 * Types of emergency notifications dispatched to citizens.
 */
public enum NotificationType {
    NEW_ALERT,
    ALERT_UPDATE,
    ALERT_CANCELLED,
    SAFETY_ADVISORY,
    SYSTEM_BROADCAST
}
