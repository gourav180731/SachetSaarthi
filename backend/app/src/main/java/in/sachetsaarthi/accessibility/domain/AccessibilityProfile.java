package in.sachetsaarthi.accessibility.domain;

/**
 * Citizen accessibility preference profile.
 */
public record AccessibilityProfile(
        boolean highContrast,
        boolean largeText,
        boolean screenReaderOptimized,
        boolean autoReadAloud,
        boolean simplifiedLanguage
) {
    public static AccessibilityProfile defaultProfile() {
        return new AccessibilityProfile(false, false, false, false, false);
    }
}
