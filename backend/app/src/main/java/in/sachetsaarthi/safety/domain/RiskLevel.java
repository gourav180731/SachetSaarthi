package in.sachetsaarthi.safety.domain;

/**
 * Structured emergency urgency and risk levels evaluated by the Safety Engine.
 */
public enum RiskLevel {
    INFORMATIONAL,
    CAUTION,
    HIGH_RISK,
    IMMEDIATE_DANGER,
    UNKNOWN;

    public boolean isCritical() {
        return this == HIGH_RISK || this == IMMEDIATE_DANGER;
    }
}
