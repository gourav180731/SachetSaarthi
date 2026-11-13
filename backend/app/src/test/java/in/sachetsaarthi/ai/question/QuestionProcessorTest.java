package in.sachetsaarthi.ai.question;

import in.sachetsaarthi.ai.config.AiProperties;
import in.sachetsaarthi.ai.intent.Intent;
import in.sachetsaarthi.ai.intent.IntentClassifier;
import in.sachetsaarthi.ai.language.Language;
import in.sachetsaarthi.ai.language.LanguageDetector;
import in.sachetsaarthi.common.error.ValidationException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class QuestionProcessorTest {

    private QuestionProcessor processor;
    private AiProperties props;

    @BeforeEach
    void setUp() {
        props = new AiProperties();
        props.setMaxQuestionLength(100);
        processor = new QuestionProcessor(props, new LanguageDetector(), new IntentClassifier());
    }

    @Test
    void nullOrBlankQuestionThrowsValidationException() {
        assertThatThrownBy(() -> processor.process(null, null, null))
                .isInstanceOf(ValidationException.class)
                .hasMessageContaining("must not be empty");

        assertThatThrownBy(() -> processor.process("   ", null, null))
                .isInstanceOf(ValidationException.class)
                .hasMessageContaining("must not be empty");
    }

    @Test
    void oversizedQuestionThrowsValidationException() {
        String longText = "a".repeat(101);
        assertThatThrownBy(() -> processor.process(longText, null, null))
                .isInstanceOf(ValidationException.class)
                .hasMessageContaining("exceeds maximum length");
    }

    @Test
    void normalizesWhitespaceSafely() {
        String input = "  What   should   I \n\t do during  a  flood?  ";
        ProcessedQuestion pq = processor.process(input, null, "en");

        assertThat(pq.originalQuestion()).isEqualTo(input);
        assertThat(pq.normalizedQuestion()).isEqualTo("What should I do during a flood?");
        assertThat(pq.intent()).isEqualTo(Intent.FLOOD_GUIDANCE);
        assertThat(pq.language()).isEqualTo(Language.EN);
    }

    @Test
    void preservesUnicodeCharactersForHindiAndMaithili() {
        String hindi = "बाढ़ आने पर क्या करें?";
        ProcessedQuestion pqHindi = processor.process(hindi, null, null);
        assertThat(pqHindi.normalizedQuestion()).isEqualTo(hindi);
        assertThat(pqHindi.language()).isEqualTo(Language.HI);
        assertThat(pqHindi.intent()).isEqualTo(Intent.FLOOD_GUIDANCE);

        String maithili = "बाढ़ आबि गेल अछि तऽ हम की करी?";
        ProcessedQuestion pqMaithili = processor.process(maithili, null, null);
        assertThat(pqMaithili.normalizedQuestion()).isEqualTo(maithili);
        assertThat(pqMaithili.language()).isEqualTo(Language.MA);
        assertThat(pqMaithili.intent()).isEqualTo(Intent.FLOOD_GUIDANCE);
    }

    @Test
    void attachesAlertIdAndTimestamp() {
        UUID alertId = UUID.randomUUID();
        ProcessedQuestion pq = processor.process("Help with emergency", alertId, "en");

        assertThat(pq.alertId()).isEqualTo(alertId);
        assertThat(pq.processedAt()).isNotNull();
    }
}
