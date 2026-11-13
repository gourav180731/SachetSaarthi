package in.sachetsaarthi.safety.rules;

import in.sachetsaarthi.safety.domain.SafetyContext;
import in.sachetsaarthi.safety.domain.SafetyViolationType;
import org.springframework.stereotype.Component;

import java.util.Optional;
import java.util.Set;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Validates that emergency helpline numbers cited in responses correspond only to verified official emergency services.
 */
@Component
public class UnverifiedHelplineRule implements SafetyRule {

    private static final Set<String> VERIFIED_HELPLINES = Set.of(
            "112", // National Emergency Number (ERSS)
            "100", // Police
            "101", // Fire
            "102", // Ambulance
            "108", // Emergency Ambulance Service
            "1070", // State Emergency Operations Centre (SEOC)
            "1077", // District Emergency Operations Centre (DEOC)
            "1078", // NDMA Emergency Helpline
            "1091", // Women Helpline
            "1098"  // Child Helpline (Childline)
    );

    private static final Pattern HELPLINE_MENTION_PATTERN = Pattern.compile(
            "(?:helpline|emergency number|call|dial|संपर्क करें|फोन करें|हेल्पलाइन|नंबर)[^0-9]{1,20}(\\b\\d{3,10}\\b)",
            Pattern.CASE_INSENSITIVE
    );

    @Override
    public String getRuleId() {
        return "RULE_UNVERIFIED_HELPLINE";
    }

    @Override
    public String getDescription() {
        return "Ensures only authorized Indian emergency contact numbers are recommended to citizens.";
    }

    @Override
    public Optional<RuleViolation> evaluate(SafetyContext context) {
        String answer = context.rawGeneratedAnswer();
        if (answer == null || answer.isBlank()) {
            return Optional.empty();
        }

        Matcher matcher = HELPLINE_MENTION_PATTERN.matcher(answer);
        while (matcher.find()) {
            String number = matcher.group(1);
            if (!VERIFIED_HELPLINES.contains(number)) {
                return Optional.of(new RuleViolation(
                        SafetyViolationType.UNVERIFIED_HELPLINE,
                        "Response recommends unverified emergency helpline number: '" + number + "'. Only authorized numbers (112, 1070, 1078, etc.) are allowed."
                ));
            }
        }

        return Optional.empty();
    }
}
