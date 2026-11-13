package in.sachetsaarthi.multilingual.service;

import in.sachetsaarthi.multilingual.domain.LanguageDetectionResult;
import in.sachetsaarthi.multilingual.domain.SupportedLanguage;
import org.springframework.stereotype.Service;

import java.util.Locale;
import java.util.Set;
import java.util.regex.Pattern;

/**
 * Identifies language, dialect markers, and code-switching (Hinglish, mixed Maithili-Hindi).
 */
@Service
public class MultilingualQuestionAnalyzer {

    private static final Pattern DEVANAGARI_PATTERN = Pattern.compile("[\\u0900-\\u097F]");
    private static final Pattern LATIN_PATTERN = Pattern.compile("[a-zA-Z]");

    // Distinctive Maithili markers (Devanagari and Latin Romanization)
    private static final Set<String> MAITHILI_MARKERS = Set.of(
            "अछि", "छथि", "छल", "हमर", "अहाँ", "कतय", "जाउ", "नहि", "आबि", "की करी", "बाढ़ि", "ठाम",
            "hamar", "achi", "ahan", "katay", "chhot", "bacha", "nahi", "karu"
    );

    // Hindi markers
    private static final Set<String> HINDI_MARKERS = Set.of(
            "है", "हैं", "क्या", "करें", "कहाँ", "हमारा", "आप", "नहीं", "बाढ़", "पानी", "सुरक्षित",
            "kya", "kare", "kaha", "pani", "hoga", "chahiye", "bachao"
    );

    public LanguageDetectionResult analyze(String text) {
        if (text == null || text.isBlank()) {
            return new LanguageDetectionResult(SupportedLanguage.HI, 0.5, false, "NONE", "UNKNOWN");
        }

        String trimmed = text.trim();
        boolean hasDevanagari = DEVANAGARI_PATTERN.matcher(trimmed).find();
        boolean hasLatin = LATIN_PATTERN.matcher(trimmed).find();

        String lower = trimmed.toLowerCase(Locale.ROOT);
        String[] words = lower.split("[\\s,?.!।]+");

        int maithiliScore = 0;
        int hindiScore = 0;
        int englishScore = 0;

        for (String word : words) {
            if (MAITHILI_MARKERS.contains(word)) maithiliScore += 2;
            if (HINDI_MARKERS.contains(word)) hindiScore += 1;
            if (isEnglishWord(word)) englishScore += 1;
        }

        // Code-switching detection
        boolean codeSwitching = false;
        String mixType = "MONOLINGUAL";

        if (hasLatin && (hindiScore > 0 || maithiliScore > 0)) {
            codeSwitching = true;
            mixType = maithiliScore > hindiScore ? "MAITHILI_ENGLISH_MIX" : "HINGLISH";
        } else if (hasDevanagari && maithiliScore > 0 && hindiScore > 0) {
            codeSwitching = true;
            mixType = "MAITHILI_HINDI_MIX";
        }

        SupportedLanguage primary;
        double confidence;

        if (maithiliScore > 0 && maithiliScore >= hindiScore) {
            primary = SupportedLanguage.MAI;
            confidence = 0.88;
        } else if (hasDevanagari || hindiScore > englishScore) {
            primary = SupportedLanguage.HI;
            confidence = 0.95;
        } else if (hasLatin && englishScore > 0 && !codeSwitching) {
            primary = SupportedLanguage.EN;
            confidence = 0.98;
        } else if (codeSwitching) {
            primary = maithiliScore > hindiScore ? SupportedLanguage.MAI : SupportedLanguage.HI;
            confidence = 0.85;
        } else {
            primary = SupportedLanguage.HI;
            confidence = 0.70;
        }

        String script = hasDevanagari && hasLatin ? "MIXED" : hasDevanagari ? "DEVANAGARI" : hasLatin ? "LATIN" : "OTHER";

        return new LanguageDetectionResult(primary, confidence, codeSwitching, mixType, script);
    }

    private boolean isEnglishWord(String word) {
        return Set.of("what", "where", "when", "how", "flood", "help", "danger", "water", "safe", "should", "evacuate", "warning", "stay").contains(word);
    }
}
