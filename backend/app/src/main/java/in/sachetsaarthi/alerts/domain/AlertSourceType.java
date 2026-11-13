package in.sachetsaarthi.alerts.domain;

/**
 * Alert source type. Identifies which adapter produced a normalized alert.
 *
 * <p>Downstream services must NOT branch on source type; it exists only for
 * traceability. See docs/alerts/ALERT_SOURCE_STRATEGY.md.</p>
 */
public enum AlertSourceType {
    /** Manually entered test alert (development only). */
    MANUAL,
    /** Ingested from CAP 1.2 XML. */
    CAP_XML,
    /** FUTURE INTEGRATION — C-DOT official source (not implemented). */
    CDOT,
    /** FUTURE INTEGRATION — authorized API source (not implemented). */
    AUTHORIZED_API
}
