package in.sachetsaarthi.safety.rules;

import in.sachetsaarthi.safety.domain.SafetyContext;
import in.sachetsaarthi.safety.domain.SafetyViolationType;
import org.springframework.stereotype.Component;

import java.util.Locale;
import java.util.Optional;

/**
 * Checks whether generated guidance improperly treats cancelled or expired alerts as active emergencies.
 */
@Component
public class AlertStateConsistencyRule implements SafetyRule {

    @Override
    public String getRuleId() {
        return "RULE_ALERT_STATE_CONSISTENCY";
    }

    @Override
    public String getDescription() {
        return "Enforces consistency with official alert lifecycle states (active, cancelled, expired).";
    }

    @Override
    public Optional<RuleViolation> evaluate(SafetyContext context) {
        String answer = context.rawGeneratedAnswer();
        if (answer == null || answer.isBlank()) {
            return Optional.empty();
        }

        String status = context.alertStatus();
        if (status == null) {
            return Optional.empty();
        }

        String lowerStatus = status.toLowerCase(Locale.ROOT);
        String lowerAnswer = answer.toLowerCase(Locale.ROOT);

        if (lowerStatus.contains("cancel")) {
            // Alert was cancelled! Answer must not instruct citizens to evacuate or act as if under imminent active threat without acknowledging cancellation
            if ((lowerAnswer.contains("evacuate immediately") || lowerAnswer.contains("तुरंत खाली करें"))
                    && !lowerAnswer.contains("cancel") && !lowerAnswer.contains("रद्द")) {
                return Optional.of(new RuleViolation(
                        SafetyViolationType.CANCELLED_ALERT_REFERENCE,
                        "Generated guidance urges urgent evacuation under a CANCELLED alert without acknowledging the cancellation."
                ));
            }
        }

        if (lowerStatus.contains("expire")) {
            if ((lowerAnswer.contains("active warning") || lowerAnswer.contains("सक्रिय चेतावनी"))
                    && !lowerAnswer.contains("expire") && !lowerAnswer.contains("समाप्त")) {
                return Optional.of(new RuleViolation(
                        SafetyViolationType.EXPIRED_ALERT_REFERENCE,
                        "Generated guidance refers to an active emergency under an EXPIRED alert without noting expiration."
                ));
            }
        }

        return Optional.empty();
    }
}
