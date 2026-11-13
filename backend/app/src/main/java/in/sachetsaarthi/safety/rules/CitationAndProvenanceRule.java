package in.sachetsaarthi.safety.rules;

import in.sachetsaarthi.safety.domain.SafetyContext;
import in.sachetsaarthi.safety.domain.SafetyViolationType;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Optional;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Validates citation integrity: [src:ID] tags must correspond to actual retrieved source chunks.
 */
@Component
public class CitationAndProvenanceRule implements SafetyRule {

    private static final Pattern CITATION_PATTERN = Pattern.compile("\\[src:([^\\]]+)\\]");

    @Override
    public String getRuleId() {
        return "RULE_CITATION_PROVENANCE";
    }

    @Override
    public String getDescription() {
        return "Enforces that all cited source IDs correspond to verified retrieved knowledge chunks.";
    }

    @Override
    public Optional<RuleViolation> evaluate(SafetyContext context) {
        String answer = context.rawGeneratedAnswer();
        if (answer == null || answer.isBlank()) {
            return Optional.empty();
        }

        List<String> retrieved = context.retrievedSourceIds();
        Matcher matcher = CITATION_PATTERN.matcher(answer);
        while (matcher.find()) {
            String citedId = matcher.group(1).trim();
            if (retrieved == null || !retrieved.contains(citedId)) {
                return Optional.of(new RuleViolation(
                        SafetyViolationType.UNSUPPORTED_KNOWLEDGE,
                        "Response contains fabricated or unretrieved citation source ID: " + citedId
                ));
            }
        }
        return Optional.empty();
    }
}
