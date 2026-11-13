package in.sachetsaarthi.offline.domain;

import java.util.List;
import java.util.Map;

public record OfflineKnowledgeMatch(
        AnswerCard card,
        String matchedLanguage,
        double score,
        String matchLayer,
        String answerText,
        List<String> steps,
        String criticalWarning,
        Map<String, Object> escalation,
        boolean isLiveFactAbstention
) {
    public static OfflineKnowledgeMatch empty() {
        return new OfflineKnowledgeMatch(null, "en", 0.0, "NONE", null, List.of(), null, Map.of(), false);
    }

    public boolean hasMatch() {
        return card != null && answerText != null && !answerText.isBlank();
    }
}
