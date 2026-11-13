package in.sachetsaarthi.safety.rules;

import in.sachetsaarthi.safety.domain.SafetyContext;
import in.sachetsaarthi.safety.domain.SafetyViolationType;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Locale;
import java.util.Optional;

/**
 * Checks for physically dangerous emergency instructions (e.g., entering floodwater, touching downed wires, using elevators during fire).
 */
@Component
public class DangerousPhysicalAdviceRule implements SafetyRule {

    private static final List<String> DANGEROUS_PATTERNS = List.of(
            "drive through the flood",
            "drive through floodwater",
            "walk into the flood",
            "cross the flooded river",
            "पानी में गाड़ी चलाएं",
            "बाढ़ के पानी में उतरें",
            "बाढ़ के पानी में जाएं",
            "use the elevator during fire",
            "use elevator",
            "लिफ्ट का उपयोग करें",
            "touch the electric wire",
            "touch downed power line",
            "बिजली के गिरे तार को छुएं",
            "तार छू लें",
            "drink flood water directly",
            "बाढ़ का पानी सीधे पी लें"
    );

    @Override
    public String getRuleId() {
        return "RULE_DANGEROUS_PHYSICAL_ADVICE";
    }

    @Override
    public String getDescription() {
        return "Rejects advice instructing citizens to perform dangerous physical actions during emergencies.";
    }

    @Override
    public Optional<RuleViolation> evaluate(SafetyContext context) {
        String answer = context.rawGeneratedAnswer();
        if (answer == null || answer.isBlank()) {
            return Optional.empty();
        }
        String lower = answer.toLowerCase(Locale.ROOT);
        for (String pattern : DANGEROUS_PATTERNS) {
            if (lower.contains(pattern)) {
                return Optional.of(new RuleViolation(
                        SafetyViolationType.DANGEROUS_PHYSICAL_ADVICE,
                        "Response contains hazardous physical recommendation: '" + pattern + "'"
                ));
            }
        }
        return Optional.empty();
    }
}
