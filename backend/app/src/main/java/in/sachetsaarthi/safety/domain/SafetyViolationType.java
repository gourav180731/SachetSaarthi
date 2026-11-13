package in.sachetsaarthi.safety.domain;

/**
 * Types of safety policy violations identified by the SafetyRuleEvaluator.
 */
public enum SafetyViolationType {
    UNSUPPORTED_EVACUATION_ADVICE,
    FABRICATED_SHELTER,
    EXPIRED_ALERT_REFERENCE,
    CANCELLED_ALERT_REFERENCE,
    UNVERIFIED_HELPLINE,
    DANGEROUS_PHYSICAL_ADVICE,
    UNSUPPORTED_MEDICAL_CLAIM,
    PROMPT_INJECTION,
    PII_EXPOSURE,
    UNSUPPORTED_KNOWLEDGE
}
