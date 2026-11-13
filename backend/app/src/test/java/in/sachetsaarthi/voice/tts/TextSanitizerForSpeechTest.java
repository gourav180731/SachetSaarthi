package in.sachetsaarthi.voice.tts;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class TextSanitizerForSpeechTest {

    private TextSanitizerForSpeech sanitizer;

    @BeforeEach
    void setUp() {
        sanitizer = new TextSanitizerForSpeech();
    }

    @Test
    @DisplayName("Strips internal [src:...] citations completely from speech text")
    void stripsCitations() {
        String input = "Please move to higher ground [src:doc-chunk-12345] and shut off electricity [src:ndma-sop-99].";
        String cleaned = sanitizer.sanitizeForSpeech(input);
        assertFalse(cleaned.contains("[src:"));
        assertFalse(cleaned.contains("doc-chunk-12345"));
        assertFalse(cleaned.contains("ndma-sop-99"));
        assertEquals("Please move to higher ground and shut off electricity.", cleaned);
    }

    @Test
    @DisplayName("Strips markdown asterisks, hashes, and URLs")
    void stripsMarkdownAndUrls() {
        String input = "### Emergency Guide\n* **Do not** enter water. Visit https://ndma.gov.in for updates.";
        String cleaned = sanitizer.sanitizeForSpeech(input);
        assertFalse(cleaned.contains("*"));
        assertFalse(cleaned.contains("#"));
        assertFalse(cleaned.contains("https://"));
        assertTrue(cleaned.contains("Do not enter water. Visit for updates."));
    }

    @Test
    @DisplayName("Segments long text on natural Hindi and English sentence boundaries")
    void segmentsText() {
        String input = "बाढ़ के समय ऊंचे स्थान पर जाएं। बिजली के खंभों से दूर रहें। क्या आपको अन्य सहायता चाहिए?";
        List<String> segments = sanitizer.segmentText(input, 35);
        assertTrue(segments.size() >= 2);
        for (String segment : segments) {
            assertTrue(segment.length() <= 40);
        }
    }
}
