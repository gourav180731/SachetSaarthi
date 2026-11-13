package in.sachetsaarthi.safety.domain;

import java.util.Collections;
import java.util.List;
import java.util.Set;
import java.util.UUID;

/**
 * Context evaluated by the Emergency Safety Engine.
 */
public record SafetyContext(
        UUID conversationId,
        String userQuestion,
        String rawGeneratedAnswer,
        String language,
        EmergencyCategory category,
        String alertStatus,
        String alertUrgency,
        String alertSeverity,
        List<String> retrievedSourceIds,
        List<String> retrievedKnowledgeSnippets,
        Set<VulnerabilityFlag> vulnerabilities
) {
    public SafetyContext {
        if (retrievedSourceIds == null) retrievedSourceIds = Collections.emptyList();
        if (retrievedKnowledgeSnippets == null) retrievedKnowledgeSnippets = Collections.emptyList();
        if (vulnerabilities == null) vulnerabilities = Collections.emptySet();
    }
}
