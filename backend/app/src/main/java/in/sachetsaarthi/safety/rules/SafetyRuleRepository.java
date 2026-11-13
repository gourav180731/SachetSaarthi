package in.sachetsaarthi.safety.rules;

import org.springframework.stereotype.Component;

import java.util.Collections;
import java.util.List;

/**
 * Registry of all configured SafetyRule beans.
 */
@Component
public class SafetyRuleRepository {

    private final List<SafetyRule> rules;

    public SafetyRuleRepository(List<SafetyRule> rules) {
        this.rules = rules != null ? List.copyOf(rules) : Collections.emptyList();
    }

    public List<SafetyRule> getRules() {
        return rules;
    }
}
