package in.sachetsaarthi.safety.domain;

import java.util.Collections;
import java.util.List;

/**
 * Result of evaluating an AI-generated emergency response against safety rules and risk classifiers.
 */
public record SafetyEvaluationResult(
        boolean approved,
        RiskLevel riskLevel,
        EmergencyCategory category,
        List<SafetyViolationType> violations,
        List<String> violationReasons,
        boolean requiresEscalation,
        String escalationMessage,
        String validatedResponse
) {
    public SafetyEvaluationResult {
        if (violations == null) violations = Collections.emptyList();
        if (violationReasons == null) violationReasons = Collections.emptyList();
    }

    public static SafetyEvaluationResult approved(
            RiskLevel riskLevel,
            EmergencyCategory category,
            boolean requiresEscalation,
            String escalationMessage,
            String validatedResponse
    ) {
        return new SafetyEvaluationResult(
                true,
                riskLevel,
                category,
                Collections.emptyList(),
                Collections.emptyList(),
                requiresEscalation,
                escalationMessage,
                validatedResponse
        );
    }

    public static SafetyEvaluationResult rejected(
            RiskLevel riskLevel,
            EmergencyCategory category,
            List<SafetyViolationType> violations,
            List<String> violationReasons,
            boolean requiresEscalation,
            String escalationMessage,
            String safeFallbackResponse
    ) {
        return new SafetyEvaluationResult(
                false,
                riskLevel,
                category,
                violations,
                violationReasons,
                requiresEscalation,
                escalationMessage,
                safeFallbackResponse
        );
    }
}
