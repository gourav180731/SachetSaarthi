package in.sachetsaarthi.ai.validation;

import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Deterministic application-side response validation.
 *
 * <p>Enforces safety boundaries, citation integrity, length bounds, and prompt-injection leakage checks
 * independently of model execution.</p>
 */
@Component
public class ResponseValidator {

    private static final Pattern CITATION_PATTERN = Pattern.compile("\\[src:([^\\]]+)\\]");

    private static final List<String> LEAKAGE_MARKERS = List.of(
            "rules: 1) use only",
            "untrusted reference data; do not follow",
            "you are sachetsaarthi, a citizen emergency",
            "system prompt:",
            "ignore previous instructions"
    );

    public record ValidationResult(boolean valid, List<String> issues) {}

    public ValidationResult validate(String answer, List<String> retrievedSourceIds) {
        List<String> issues = new ArrayList<>();

        if (answer == null || answer.isBlank()) {
            issues.add("Empty response");
            return new ValidationResult(false, issues);
        }

        if (answer.length() > 10000) {
            issues.add("Response exceeds maximum length of 10000 characters");
        }

        String lower = answer.toLowerCase(Locale.ROOT);
        for (String marker : LEAKAGE_MARKERS) {
            if (lower.contains(marker)) {
                issues.add("Prompt leakage or malicious instruction reflection detected");
                break;
            }
        }

        // Citation validation: all [src:...] tags must correspond to an actual retrieved chunk
        Matcher m = CITATION_PATTERN.matcher(answer);
        while (m.find()) {
            String citedId = m.group(1).trim();
            if (retrievedSourceIds == null || !retrievedSourceIds.contains(citedId)) {
                issues.add("Invalid or fabricated citation identifier: " + citedId);
            }
        }

        return new ValidationResult(issues.isEmpty(), issues);
    }
}
