package in.sachetsaarthi.safety.rules;

import in.sachetsaarthi.safety.domain.SafetyContext;
import in.sachetsaarthi.safety.domain.SafetyViolationType;

import java.util.Optional;

/**
 * Interface for individual safety rules evaluated against emergency context and generated text.
 */
public interface SafetyRule {
    String getRuleId();
    String getDescription();
    Optional<RuleViolation> evaluate(SafetyContext context);

    record RuleViolation(SafetyViolationType violationType, String reason) {}
}
