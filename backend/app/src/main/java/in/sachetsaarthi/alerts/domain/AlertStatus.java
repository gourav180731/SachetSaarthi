package in.sachetsaarthi.alerts.domain;

/**
 * Alert lifecycle status. Normalized from both manual and CAP sources.
 *
 * <p>Lifecycle transitions are governed by {@code AlertLifecycleService}; see
 * docs/alerts/ALERT_LIFECYCLE.md.</p>
 */
public enum AlertStatus {
    DRAFT,
    VALIDATED,
    ACTIVE,
    UPDATED,
    CANCELLED,
    EXPIRED
}
