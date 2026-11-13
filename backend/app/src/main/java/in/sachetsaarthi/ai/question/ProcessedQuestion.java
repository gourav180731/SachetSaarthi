package in.sachetsaarthi.ai.question;

import in.sachetsaarthi.ai.intent.Intent;
import in.sachetsaarthi.ai.language.Language;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

public record ProcessedQuestion(
        String originalQuestion,
        String normalizedQuestion,
        Language language,
        double languageConfidence,
        Intent intent,
        List<String> entities,
        UUID alertId,
        Instant processedAt
) {}