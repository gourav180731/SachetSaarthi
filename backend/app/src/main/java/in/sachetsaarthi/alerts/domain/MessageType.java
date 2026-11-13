package in.sachetsaarthi.alerts.domain;

/**
 * CAP 1.2 msgType. Values per OASIS CAP 1.2 specification.
 */
public enum MessageType {
    ALERT,
    UPDATE,
    CANCEL,
    ACK,
    ERROR
}
