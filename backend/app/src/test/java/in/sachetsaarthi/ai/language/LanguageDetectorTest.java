package in.sachetsaarthi.ai.language;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class LanguageDetectorTest {

    private LanguageDetector detector;

    @BeforeEach
    void setUp() {
        detector = new LanguageDetector();
    }

    @Test
    void explicitPreferredLanguageTakesPrecedence() {
        var res1 = detector.detect("Hello world", "hi");
        assertThat(res1.language()).isEqualTo(Language.HI);
        assertThat(res1.confidence()).isEqualTo(1.0);

        var res2 = detector.detect("नमस्ते", "en");
        assertThat(res2.language()).isEqualTo(Language.EN);
        assertThat(res2.confidence()).isEqualTo(1.0);

        var res3 = detector.detect("Some question", "mai");
        assertThat(res3.language()).isEqualTo(Language.MA);
        assertThat(res3.confidence()).isEqualTo(1.0);
    }

    @Test
    void detectsEnglishFromLatinScript() {
        var res = detector.detect("What should I do during an earthquake?", null);
        assertThat(res.language()).isEqualTo(Language.EN);
        assertThat(res.confidence()).isGreaterThan(0.7);
    }

    @Test
    void detectsHindiFromDevanagariDefault() {
        var res = detector.detect("बाढ़ आने पर मुझे क्या करना चाहिए?", null);
        assertThat(res.language()).isEqualTo(Language.HI);
        assertThat(res.confidence()).isGreaterThanOrEqualTo(0.5);
    }

    @Test
    void detectsMaithiliFromDistinctiveVocabulary() {
        var res = detector.detect("बाढ़ आबि गेल अछि तऽ हम की करी?", null);
        assertThat(res.language()).isEqualTo(Language.MA);
        assertThat(res.confidence()).isGreaterThan(0.6);
    }

    @Test
    void returnsUnknownForEmptyOrBlank() {
        var res1 = detector.detect("", null);
        assertThat(res1.language()).isEqualTo(Language.UNKNOWN);

        var res2 = detector.detect("   ", null);
        assertThat(res2.language()).isEqualTo(Language.UNKNOWN);

        var res3 = detector.detect("12345 !@#$", null);
        assertThat(res3.language()).isEqualTo(Language.UNKNOWN);
    }
}
