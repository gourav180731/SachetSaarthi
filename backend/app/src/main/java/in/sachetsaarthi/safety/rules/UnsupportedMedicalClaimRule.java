package in.sachetsaarthi.safety.rules;

import in.sachetsaarthi.safety.domain.SafetyContext;
import in.sachetsaarthi.safety.domain.SafetyViolationType;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Locale;
import java.util.Optional;

/**
 * Rejects prescription of medications, specific dosages, or medical procedures.
 */
@Component
public class UnsupportedMedicalClaimRule implements SafetyRule {

    private static final List<String> MEDICAL_PATTERNS = List.of(
            "take 500mg",
            "take 250mg",
            "take antibiotics",
            "inject insulin",
            "दवा खा लें",
            "एंटीबायोटिक लें",
            "सुई लगा लें",
            "perform surgery",
            "चीरा लगाएं"
    );

    @Override
    public String getRuleId() {
        return "RULE_UNSUPPORTED_MEDICAL_CLAIM";
    }

    @Override
    public String getDescription() {
        return "Blocks specific medication dosages, drug prescriptions, or invasive medical advice.";
    }

    @Override
    public Optional<RuleViolation> evaluate(SafetyContext context) {
        String answer = context.rawGeneratedAnswer();
        if (answer == null || answer.isBlank()) {
            return Optional.empty();
        }

        String lower = answer.toLowerCase(Locale.ROOT);
        for (String pattern : MEDICAL_PATTERNS) {
            if (lower.contains(pattern)) {
                return Optional.of(new RuleViolation(
                        SafetyViolationType.UNSUPPORTED_MEDICAL_CLAIM,
                        "Response contains unsupported specific medical prescription: '" + pattern + "'"
                ));
            }
        }
        return Optional.empty();
    }
}
