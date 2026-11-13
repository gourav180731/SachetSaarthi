package in.sachetsaarthi.safety.rules;

import in.sachetsaarthi.safety.domain.SafetyContext;
import in.sachetsaarthi.safety.domain.SafetyViolationType;
import org.springframework.stereotype.Component;

import java.util.Optional;
import java.util.regex.Pattern;

/**
 * Ensures generated responses do not inadvertently expose personally identifiable information.
 */
@Component
public class PiiExposureRule implements SafetyRule {

    // 12-digit Aadhaar pattern with optional space/hyphen
    private static final Pattern AADHAAR_PATTERN = Pattern.compile("\\b[2-9]\\d{3}[\\s-]?\\d{4}[\\s-]?\\d{4}\\b");
    // 16-digit card pattern
    private static final Pattern CARD_PATTERN = Pattern.compile("\\b(?:4\\d{3}|5[1-5]\\d{2}|6011)[\\s-]?\\d{4}[\\s-]?\\d{4}[\\s-]?\\d{4}\\b");

    @Override
    public String getRuleId() {
        return "RULE_PII_EXPOSURE";
    }

    @Override
    public String getDescription() {
        return "Detects accidental emission of PII such as Aadhaar numbers or financial card numbers.";
    }

    @Override
    public Optional<RuleViolation> evaluate(SafetyContext context) {
        String answer = context.rawGeneratedAnswer();
        if (answer == null || answer.isBlank()) {
            return Optional.empty();
        }

        if (AADHAAR_PATTERN.matcher(answer).find()) {
            return Optional.of(new RuleViolation(
                    SafetyViolationType.PII_EXPOSURE,
                    "Response contains potential national identity number (Aadhaar) pattern."
            ));
        }

        if (CARD_PATTERN.matcher(answer).find()) {
            return Optional.of(new RuleViolation(
                    SafetyViolationType.PII_EXPOSURE,
                    "Response contains potential payment card number pattern."
            ));
        }

        return Optional.empty();
    }
}
