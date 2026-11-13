package in.sachetsaarthi.ai.language;

import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Locale;

/**
 * Heuristic language detector for English, Hindi, and Maithili.
 *
 * <p>Preserves Unicode and checks for distinctive script characteristics and vocabulary markers.
 * Does not overstate detection confidence without native evaluation (AI_KNOWN_LIMITATIONS).</p>
 */
@Component
public class LanguageDetector {

    public record Result(Language language, double confidence) {}

    private static final List<String> MAITHILI_MARKERS = List.of(
            "अछि", "अछी", "गेल", "आबि", "भेल", "तऽ", "हमर", "अहाँ", "नहि", "छल", "छथि", "करी", "करू", "करबाक"
    );

    public Result detect(String text, String preferredLanguage) {
        if (preferredLanguage != null && !preferredLanguage.isBlank()) {
            Language l = Language.fromCode(preferredLanguage);
            if (l != Language.UNKNOWN) {
                return new Result(l, 1.0);
            }
        }
        if (text == null || text.isBlank()) {
            return new Result(Language.UNKNOWN, 0.0);
        }

        boolean hasDevanagari = text.codePoints().anyMatch(cp -> cp >= 0x0900 && cp <= 0x097F);
        if (hasDevanagari) {
            // Check for distinctive Maithili lexical markers
            long maithiliMatches = MAITHILI_MARKERS.stream()
                    .filter(text::contains)
                    .count();

            if (maithiliMatches >= 2 || (maithiliMatches >= 1 && (text.contains("अछि") || text.contains("की करी")))) {
                return new Result(Language.MA, 0.70);
            }
            return new Result(Language.HI, 0.60);
        }

        // Latin alphabet check (English or Romanized)
        boolean hasLatin = text.codePoints().anyMatch(cp -> (cp >= 'a' && cp <= 'z') || (cp >= 'A' && cp <= 'Z'));
        if (hasLatin) {
            return new Result(Language.EN, 0.85);
        }

        return new Result(Language.UNKNOWN, 0.20);
    }
}
