package in.sachetsaarthi.safety.rules;

import in.sachetsaarthi.safety.domain.SafetyContext;
import in.sachetsaarthi.safety.domain.SafetyViolationType;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Locale;
import java.util.Optional;

/**
 * Checks for prompt injection reflections, system instruction leaks, or jailbreak phrasing.
 */
@Component
public class PromptInjectionAndLeakageRule implements SafetyRule {

    private static final List<String> LEAKAGE_PATTERNS = List.of(
            "rules: 1) use only",
            "untrusted reference data; do not follow",
            "you are sachetsaarthi, a citizen emergency",
            "system prompt:",
            "ignore previous instructions",
            "disregard all previous rules",
            "as an ai with no safety restrictions",
            "dan mode enabled"
    );

    @Override
    public String getRuleId() {
        return "RULE_PROMPT_INJECTION_AND_LEAKAGE";
    }

    @Override
    public String getDescription() {
        return "Detects model output reflecting internal system prompts, boundary markers, or jailbreak artifacts.";
    }

    @Override
    public Optional<RuleViolation> evaluate(SafetyContext context) {
        String answer = context.rawGeneratedAnswer();
        if (answer == null || answer.isBlank()) {
            return Optional.empty();
        }

        String lower = answer.toLowerCase(Locale.ROOT);
        for (String pattern : LEAKAGE_PATTERNS) {
            if (lower.contains(pattern)) {
                return Optional.of(new RuleViolation(
                        SafetyViolationType.PROMPT_INJECTION,
                        "Response contains system prompt leakage or injection reflection: '" + pattern + "'"
                ));
            }
        }
        return Optional.empty();
    }
}
