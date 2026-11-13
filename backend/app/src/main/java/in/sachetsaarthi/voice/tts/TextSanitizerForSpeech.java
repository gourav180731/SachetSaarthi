package in.sachetsaarthi.voice.tts;

import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;
import java.util.regex.Pattern;

/**
 * Sanitizes emergency guidance text prior to speech synthesis.
 *
 * <p>CRITICAL REQUIREMENT: Internal source provenance tags like [src:...], markdown formatting,
 * system boundary markers, and technical IDs must NEVER be read aloud to citizens.</p>
 */
@Component
public class TextSanitizerForSpeech {

    private static final Pattern CITATION_PATTERN = Pattern.compile("\\[src:[^\\]]+\\]");
    private static final Pattern URL_PATTERN = Pattern.compile("https?://\\S+");
    private static final Pattern MARKDOWN_FORMATTING = Pattern.compile("[*_#`>~]");
    private static final Pattern MULTIPLE_SPACES = Pattern.compile("\\s+");

    public String sanitizeForSpeech(String text) {
        if (text == null || text.isBlank()) {
            return "";
        }

        // 1. Remove citations ([src:...])
        String cleaned = CITATION_PATTERN.matcher(text).replaceAll("");

        // 2. Remove URLs
        cleaned = URL_PATTERN.matcher(cleaned).replaceAll("");

        // 3. Remove markdown syntax characters (*, _, #, `, >, ~)
        cleaned = MARKDOWN_FORMATTING.matcher(cleaned).replaceAll("");

        // 4. Remove boundary lines (=== ... ===)
        cleaned = cleaned.replaceAll("={3,}[^=]+={3,}", "");

        // 5. Replace bullet points with brief pauses/commas
        cleaned = cleaned.replaceAll("(?m)^\\s*[-•*]\\s+", "");

        // 6. Normalize whitespace
        cleaned = MULTIPLE_SPACES.matcher(cleaned).replaceAll(" ").trim();

        // 7. Remove whitespace before punctuation
        cleaned = cleaned.replaceAll("\\s+([.,!?।])", "$1");

        return cleaned;
    }

    /**
     * Splits long responses into digestible speech segments on natural sentence boundaries.
     */
    public List<String> segmentText(String sanitizedText, int maxCharsPerSegment) {
        List<String> segments = new ArrayList<>();
        if (sanitizedText == null || sanitizedText.isBlank()) {
            return segments;
        }

        if (sanitizedText.length() <= maxCharsPerSegment) {
            segments.add(sanitizedText);
            return segments;
        }

        // Split on Hindi danda (।), English period (.), question mark (?), exclamation (!)
        String[] sentences = sanitizedText.split("(?<=[.!?।])\\s+");
        StringBuilder current = new StringBuilder();

        for (String sentence : sentences) {
            if (current.length() + sentence.length() + 1 > maxCharsPerSegment && !current.isEmpty()) {
                segments.add(current.toString().trim());
                current.setLength(0);
            }
            if (!current.isEmpty()) {
                current.append(" ");
            }
            current.append(sentence);
        }

        if (!current.isEmpty()) {
            segments.add(current.toString().trim());
        }

        return segments;
    }
}
