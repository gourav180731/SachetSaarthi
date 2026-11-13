package in.sachetsaarthi.multilingual.service;

import in.sachetsaarthi.multilingual.domain.LanguageDetectionResult;
import in.sachetsaarthi.multilingual.domain.SupportedLanguage;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class MultilingualQuestionAnalyzerTest {

    private MultilingualQuestionAnalyzer analyzer;

    @BeforeEach
    void setUp() {
        analyzer = new MultilingualQuestionAnalyzer();
    }

    @Test
    @DisplayName("Accurately identifies English disaster question")
    void identifiesEnglish() {
        LanguageDetectionResult res = analyzer.analyze("Where should I evacuate during this flood warning?");
        assertEquals(SupportedLanguage.EN, res.primaryLanguage());
        assertFalse(res.codeSwitching());
        assertEquals("LATIN", res.script());
    }

    @Test
    @DisplayName("Accurately identifies Hindi disaster question in Devanagari")
    void identifiesHindi() {
        LanguageDetectionResult res = analyzer.analyze("बाढ़ आने पर हमें क्या करना चाहिए?");
        assertEquals(SupportedLanguage.HI, res.primaryLanguage());
        assertFalse(res.codeSwitching());
        assertEquals("DEVANAGARI", res.script());
    }

    @Test
    @DisplayName("Accurately identifies Maithili disaster question with authentic markers")
    void identifiesMaithili() {
        LanguageDetectionResult res = analyzer.analyze("हमर घर में छोट बच्चा अछि। आबि की करी?");
        assertEquals(SupportedLanguage.MAI, res.primaryLanguage());
        assertEquals("DEVANAGARI", res.script());
    }

    @Test
    @DisplayName("Detects Hinglish code-switching with Latin script")
    void detectsHinglish() {
        LanguageDetectionResult res = analyzer.analyze("flood situation me kya kare?");
        assertTrue(res.codeSwitching());
        assertEquals("HINGLISH", res.detectedMixType());
    }

    @Test
    @DisplayName("Detects mixed Maithili-Hindi code-switching")
    void detectsMaithiliHindiMix() {
        LanguageDetectionResult res = analyzer.analyze("hamar ghar me paani ghus gaya hai");
        assertTrue(res.codeSwitching());
        assertEquals(SupportedLanguage.MAI, res.primaryLanguage());
    }
}
