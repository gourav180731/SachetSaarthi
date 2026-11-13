package in.sachetsaarthi.multilingual.service;

import in.sachetsaarthi.multilingual.domain.SupportedLanguage;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.Set;

/**
 * Validates regional language response quality, script integrity, and attaches transparency notices.
 */
@Service
public class RegionalLanguageQualityAssessor {

    private static final Set<String> AUTHENTIC_MAITHILI_VOCAB = Set.of(
            "अछि", "छथि", "छल", "हमर", "अहाँ", "कतय", "जाउ", "नहि", "आबि", "की करी", "बाढ़ि", "ठाम", "दियौक", "राखू"
    );

    public record QualityAssessment(
            SupportedLanguage language,
            boolean scriptValid,
            double regionalAuthenticityScore,
            List<String> qualityNotices
    ) {}

    public QualityAssessment assess(String text, SupportedLanguage language) {
        List<String> notices = new ArrayList<>();
        boolean scriptValid = true;
        double score = 1.0;

        if (language == SupportedLanguage.MAI) {
            notices.add("Maithili language support is currently EXPERIMENTAL. Critical emergency directives should be cross-verified with local authorities.");

            // Check if text uses Devanagari
            boolean hasDevanagari = text.codePoints().anyMatch(cp -> cp >= 0x0900 && cp <= 0x097F);
            if (!hasDevanagari) {
                scriptValid = false;
                notices.add("Warning: Maithili output missing Devanagari script.");
                score -= 0.3;
            }

            // Check vocabulary authenticity
            int authenticWords = 0;
            String[] words = text.split("\\s+");
            for (String word : words) {
                if (AUTHENTIC_MAITHILI_VOCAB.contains(word)) {
                    authenticWords++;
                }
            }
            if (authenticWords > 0) {
                score = Math.min(1.0, 0.7 + (authenticWords * 0.1));
            } else {
                notices.add("Notice: Response resembles translated Hindi with low authentic Maithili vocabulary density.");
                score = 0.65;
            }
        }

        return new QualityAssessment(language, scriptValid, score, notices);
    }
}
