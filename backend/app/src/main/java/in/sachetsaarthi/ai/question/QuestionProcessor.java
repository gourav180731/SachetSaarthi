package in.sachetsaarthi.ai.question;

import in.sachetsaarthi.ai.config.AiProperties;
import in.sachetsaarthi.ai.intent.Intent;
import in.sachetsaarthi.ai.intent.IntentClassifier;
import in.sachetsaarthi.ai.language.Language;
import in.sachetsaarthi.ai.language.LanguageDetector;
import in.sachetsaarthi.common.error.ValidationException;
import org.springframework.stereotype.Component;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

@Component
public class QuestionProcessor {

    private final AiProperties props;
    private final LanguageDetector languageDetector;
    private final IntentClassifier intentClassifier;

    public QuestionProcessor(AiProperties props, LanguageDetector languageDetector, IntentClassifier intentClassifier) {
        this.props = props;
        this.languageDetector = languageDetector;
        this.intentClassifier = intentClassifier;
    }

    public ProcessedQuestion process(String question, UUID alertId, String preferredLanguage) {
        if (question == null || question.isBlank()) {
            throw new ValidationException("Question must not be empty");
        }
        String trimmed = question.trim();
        if (trimmed.length() > props.getMaxQuestionLength()) {
            throw new ValidationException("Question exceeds maximum length of " + props.getMaxQuestionLength());
        }
        // Safe normalization: collapse whitespace, preserve Unicode.
        String normalized = trimmed.replaceAll("\\s+", " ");

        LanguageDetector.Result detection = languageDetector.detect(normalized, preferredLanguage);
        Intent intent = intentClassifier.classify(normalized, detection.language());

        return new ProcessedQuestion(
                question,
                normalized,
                detection.language(),
                detection.confidence(),
                intent,
                List.of(),
                alertId,
                Instant.now()
        );
    }
}