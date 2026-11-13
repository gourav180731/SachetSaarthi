package in.sachetsaarthi.multilingual.domain;

/**
 * Result of multilingual language detection, code-switching identification, and script inspection.
 */
public record LanguageDetectionResult(
        SupportedLanguage primaryLanguage,
        double confidence,
        boolean codeSwitching,
        String detectedMixType,
        String script
) {}
