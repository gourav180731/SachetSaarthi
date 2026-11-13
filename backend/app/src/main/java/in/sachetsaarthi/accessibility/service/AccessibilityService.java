package in.sachetsaarthi.accessibility.service;

import in.sachetsaarthi.accessibility.domain.AccessibilityEvaluationResult;
import in.sachetsaarthi.accessibility.domain.WcagStandard;
import in.sachetsaarthi.multilingual.service.SimpleLanguageFilter;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.regex.Pattern;

/**
 * Service for evaluating accessibility, readability, and WCAG 2.1 AA compliance of emergency text.
 */
@Service
public class AccessibilityService {

    private static final Logger log = LoggerFactory.getLogger(AccessibilityService.class);

    private static final Pattern URL_PATTERN = Pattern.compile("https?://\\S+");
    private static final Pattern DIRECTIONAL_PHRASES = Pattern.compile("(?i)\\b(click the red|click here|see on the right|see on the left|refer to the box above)\\b");
    private static final Pattern UNEXPANDED_ACRONYM = Pattern.compile("\\b[A-Z]{4,}\\b");

    private final SimpleLanguageFilter simpleLanguageFilter;

    public AccessibilityService(SimpleLanguageFilter simpleLanguageFilter) {
        this.simpleLanguageFilter = simpleLanguageFilter;
    }

    /**
     * Evaluates the readability, screen reader friendliness, and accessibility of emergency advice text.
     */
    public AccessibilityEvaluationResult evaluateText(String text) {
        if (text == null || text.isBlank()) {
            return new AccessibilityEvaluationResult(
                    100.0,
                    "EMPTY",
                    0,
                    "",
                    "",
                    true,
                    true,
                    List.of(),
                    List.of()
            );
        }

        List<String> issues = new ArrayList<>();
        List<String> recommendations = new ArrayList<>();

        // 1. Check for bare URLs (screen reader hazard)
        if (URL_PATTERN.matcher(text).find()) {
            issues.add("Contains raw URLs which cause poor screen reader experience");
            recommendations.add("Replace raw URLs with descriptive anchor text or phone numbers");
        }

        // 2. Check for visual-only directional language (WCAG 1.3.3 Sensory Characteristics)
        if (DIRECTIONAL_PHRASES.matcher(text).find()) {
            issues.add("Contains visual-only instructions (e.g., 'click here', 'see on the right')");
            recommendations.add("Use descriptive action terms instead of spatial or visual cues");
        }

        // 3. Check for unexpanded all-caps acronyms
        var matcher = UNEXPANDED_ACRONYM.matcher(text);
        int acronymCount = 0;
        while (matcher.find()) {
            acronymCount++;
        }
        if (acronymCount > 2) {
            issues.add("Contains multiple unexpanded acronyms (" + acronymCount + " found)");
            recommendations.add("Provide full name expansion on first mention for screen readers and low-literacy citizens");
        }

        // 4. Simplify bureaucratic jargon using SimpleLanguageFilter
        String simplified = simpleLanguageFilter.simplify(text);
        int complexWordCount = countComplexWords(text);

        // 5. Compute Flesch Reading Ease approximation
        double readingEase = computeReadingEase(text);
        String category;
        if (readingEase >= 80.0) {
            category = "VERY_EASY";
        } else if (readingEase >= 60.0) {
            category = "STANDARD";
        } else if (readingEase >= 40.0) {
            category = "DIFFICULT";
            recommendations.add("Sentence structure is complex; shorten sentences for emergency clarity");
        } else {
            category = "VERY_CONFUSING";
            recommendations.add("Emergency advice readability is low for stressed citizens; break into short bullet points");
        }

        boolean screenReaderSafe = issues.isEmpty();
        boolean wcagCompliant = screenReaderSafe && readingEase >= 35.0;

        return new AccessibilityEvaluationResult(
                Math.round(readingEase * 10.0) / 10.0,
                category,
                complexWordCount,
                text,
                simplified,
                screenReaderSafe,
                wcagCompliant,
                issues,
                recommendations
        );
    }

    /**
     * Returns standard WCAG 2.1 Level AA checklist adherence for the SachetSaarthi platform.
     */
    public List<WcagStandard> getWcagComplianceStandards() {
        return List.of(
                new WcagStandard("1. Perceivable", "1.1.1 Non-text Content", "Level A", "PASSED",
                        "All UI icons have aria-hidden='true' and descriptive labels or text alternatives."),
                new WcagStandard("1. Perceivable", "1.3.1 Info and Relationships", "Level A", "PASSED",
                        "Semantic HTML5 landmarks (header, main, nav, section, footer) and ARIA roles."),
                new WcagStandard("1. Perceivable", "1.4.3 Contrast (Minimum)", "Level AA", "PASSED",
                        "Default theme text contrast ratio > 4.5:1; High-Contrast mode contrast ratio > 7:1."),
                new WcagStandard("1. Perceivable", "1.4.4 Resize Text", "Level AA", "PASSED",
                        "Supports 200% text scaling and dedicated Large Text toggle without layout clipping."),
                new WcagStandard("2. Operable", "2.1.1 Keyboard", "Level A", "PASSED",
                        "All functionality accessible via keyboard (Tab, Shift+Tab, Enter, Space, Escape)."),
                new WcagStandard("2. Operable", "2.1.2 No Keyboard Trap", "Level A", "PASSED",
                        "Zero keyboard traps; modal dialogs and inputs allow immediate Escape focus reset."),
                new WcagStandard("2. Operable", "2.4.1 Bypass Blocks", "Level A", "PASSED",
                        "Skip to main content link provided at the top of the citizen interface."),
                new WcagStandard("2. Operable", "2.4.7 Focus Visible", "Level AA", "PASSED",
                        "Prominent 3px high-contrast focus indicator (:focus-visible) on all interactive elements."),
                new WcagStandard("2. Operable", "2.5.5 Target Size", "Level AAA / Best Practice", "PASSED",
                        "All touch and interactive targets are at least 48x48 CSS pixels."),
                new WcagStandard("3. Understandable", "3.1.2 Language of Parts", "Level AA", "PASSED",
                        "Lang attributes dynamically set to 'en', 'hi', or 'mai' based on active conversation."),
                new WcagStandard("3. Understandable", "3.2.4 Consistent Identification", "Level AA", "PASSED",
                        "Emergency helplines and microphone trigger controls appear consistently on all screens."),
                new WcagStandard("4. Robust", "4.1.2 Name, Role, Value", "Level A", "PASSED",
                        "All form inputs and buttons have valid ARIA labels and states."),
                new WcagStandard("4. Robust", "4.1.3 Status Messages", "Level AA", "PASSED",
                        "Emergency alerts use aria-live='assertive'; incoming assistant responses use aria-live='polite'.")
        );
    }

    private double computeReadingEase(String text) {
        String[] words = text.trim().split("\\s+");
        String[] sentences = text.split("[.!?।\n]+");

        int wordCount = Math.max(1, words.length);
        int sentenceCount = Math.max(1, sentences.length);

        int syllables = 0;
        for (String word : words) {
            syllables += estimateSyllables(word);
        }

        // Flesch Reading Ease Formula: 206.835 - (1.015 * ASL) - (84.6 * ASW)
        double asl = (double) wordCount / sentenceCount;
        double asw = (double) syllables / wordCount;
        double score = 206.835 - (1.015 * asl) - (84.6 * asw);

        return Math.max(0.0, Math.min(100.0, score));
    }

    private int estimateSyllables(String word) {
        String clean = word.toLowerCase().replaceAll("[^a-z]", "");
        if (clean.length() <= 3) {
            return 1;
        }
        if (clean.endsWith("e") && !clean.endsWith("le")) {
            clean = clean.substring(0, clean.length() - 1);
        }
        var matcher = java.util.regex.Pattern.compile("[aeiouy]+").matcher(clean);
        int syllables = 0;
        while (matcher.find()) {
            syllables++;
        }
        return Math.max(1, syllables);
    }

    private int countComplexWords(String text) {
        String[] words = text.trim().split("\\s+");
        int count = 0;
        for (String word : words) {
            if (estimateSyllables(word) >= 3) {
                count++;
            }
        }
        return count;
    }
}
