package in.sachetsaarthi.accessibility.domain;

import java.util.List;

/**
 * Result of an accessibility and plain-language evaluation on emergency guidance.
 */
public record AccessibilityEvaluationResult(
        double readabilityScore,
        String readingEaseCategory,
        int complexWordCount,
        String originalText,
        String simplifiedText,
        boolean screenReaderSafe,
        boolean wcagCompliant,
        List<String> issuesFound,
        List<String> recommendations
) {
}
