package in.sachetsaarthi.safety.rules;

import in.sachetsaarthi.safety.domain.SafetyContext;
import in.sachetsaarthi.safety.domain.SafetyViolationType;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * Executes registered safety rules sequentially and aggregates any detected violations.
 */
@Component
public class SafetyRuleEvaluator {

    private final SafetyRuleRepository ruleRepository;

    public SafetyRuleEvaluator(SafetyRuleRepository ruleRepository) {
        this.ruleRepository = ruleRepository;
    }

    public record EvaluationOutcome(
            boolean passed,
            List<SafetyViolationType> violations,
            List<String> reasons
    ) {}

    public EvaluationOutcome evaluate(SafetyContext context) {
        List<SafetyViolationType> violations = new ArrayList<>();
        List<String> reasons = new ArrayList<>();

        for (SafetyRule rule : ruleRepository.getRules()) {
            Optional<SafetyRule.RuleViolation> result = rule.evaluate(context);
            if (result.isPresent()) {
                SafetyRule.RuleViolation violation = result.get();
                violations.add(violation.violationType());
                reasons.add(rule.getRuleId() + ": " + violation.reason());
            }
        }

        return new EvaluationOutcome(violations.isEmpty(), violations, reasons);
    }
}
