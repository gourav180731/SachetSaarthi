package in.sachetsaarthi.conversation.context;

import in.sachetsaarthi.ai.intent.Intent;
import in.sachetsaarthi.conversation.domain.ConversationContextSummary;
import in.sachetsaarthi.conversation.domain.ConversationMessage;
import in.sachetsaarthi.conversation.domain.MessageRole;
import in.sachetsaarthi.conversation.repository.ConversationContextRepository;
import org.springframework.stereotype.Component;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.UUID;

/**
 * Extracts, summarizes, and updates conversational context across turns.
 * Preserves emergency details, detects corrections and topic switches,
 * while preventing fabricated assumptions from leaking into memory.
 */
@Component
public class ConversationSummarizer {

    private final ConversationContextRepository contextRepository;

    public ConversationSummarizer(ConversationContextRepository contextRepository) {
        this.contextRepository = contextRepository;
    }

    /**
     * Updates or initializes the context summary for a conversation given recent messages and current intent.
     */
    public ConversationContextSummary updateContext(UUID conversationId,
                                                    List<ConversationMessage> recentMessages,
                                                    Intent currentIntent,
                                                    String latestUserMessage) {
        ConversationContextSummary existing = contextRepository.findByConversationId(conversationId)
                .orElseGet(() -> new ConversationContextSummary(
                        UUID.randomUUID(),
                        conversationId,
                        "",
                        null,
                        null,
                        null,
                        null,
                        Instant.now()
                ));

        String hazard = detectHazard(currentIntent, latestUserMessage, existing.getCurrentHazard());
        String vulnerability = extractVulnerability(recentMessages, latestUserMessage, existing.getVulnerabilityInfo());
        String correction = extractCorrection(latestUserMessage, existing.getLastCorrectedInfo());

        // Topic switch detection: If current intent indicates a hazard change (e.g. FIRE while hazard was FLOOD)
        if (isTopicSwitch(currentIntent, existing.getCurrentHazard())) {
            hazard = currentIntent.name().replace("_GUIDANCE", "");
            vulnerability = extractVulnerabilityFromSingleMessage(latestUserMessage);
            correction = null;
        }

        // Build compact context summary string
        List<String> summaryLines = new ArrayList<>();
        if (hazard != null && !hazard.isBlank()) {
            summaryLines.add("Hazard: " + hazard);
        }
        if (vulnerability != null && !vulnerability.isBlank()) {
            summaryLines.add("Household Circumstances: " + vulnerability);
        }
        if (correction != null && !correction.isBlank()) {
            summaryLines.add("Latest Citizen Correction: " + correction);
        }

        String summaryText = summaryLines.isEmpty() ? null : String.join(" | ", summaryLines);

        existing.setCurrentHazard(hazard);
        existing.setVulnerabilityInfo(vulnerability);
        existing.setLastCorrectedInfo(correction);
        existing.setContextSummary(summaryText);
        existing.setUpdatedAt(Instant.now());

        return contextRepository.save(existing);
    }

    private String detectHazard(Intent intent, String message, String previousHazard) {
        if (intent == Intent.FLOOD_GUIDANCE) return "FLOOD";
        if (intent == Intent.EARTHQUAKE_GUIDANCE) return "EARTHQUAKE";
        if (intent == Intent.CYCLONE_GUIDANCE) return "CYCLONE";
        if (intent == Intent.FIRE_GUIDANCE) return "FIRE";
        if (intent == Intent.LANDSLIDE_GUIDANCE) return "LANDSLIDE";

        String lower = message.toLowerCase(Locale.ROOT);
        if (lower.contains("flood") || lower.contains("बाढ़") || lower.contains("बाढ़ि") || lower.contains("पानी घुस")) return "FLOOD";
        if (lower.contains("earthquake") || lower.contains("भूकंप") || lower.contains("भूकम्प")) return "EARTHQUAKE";
        if (lower.contains("cyclone") || lower.contains("चक्रवात") || lower.contains("तूफान")) return "CYCLONE";
        if (lower.contains("fire") || lower.contains("आग") || lower.contains("आगि")) return "FIRE";
        if (lower.contains("landslide") || lower.contains("भूस्खलन")) return "LANDSLIDE";

        return previousHazard;
    }

    private boolean isTopicSwitch(Intent intent, String previousHazard) {
        if (previousHazard == null || intent == null) return false;
        String cur = intent.name();
        if (cur.equals("FIRE_GUIDANCE") && !previousHazard.equals("FIRE")) return true;
        if (cur.equals("EARTHQUAKE_GUIDANCE") && !previousHazard.equals("EARTHQUAKE")) return true;
        if (cur.equals("FLOOD_GUIDANCE") && !previousHazard.equals("FLOOD")) return true;
        return false;
    }

    private String extractVulnerability(List<ConversationMessage> messages, String latestMessage, String existingVulnerability) {
        StringBuilder vuln = new StringBuilder();
        if (existingVulnerability != null && !existingVulnerability.isBlank()) {
            vuln.append(existingVulnerability);
        }

        String single = extractVulnerabilityFromSingleMessage(latestMessage);
        if (single != null) {
            if (!vuln.toString().contains(single)) {
                if (vuln.length() > 0) vuln.append("; ");
                vuln.append(single);
            }
        }

        return vuln.length() == 0 ? null : vuln.toString();
    }

    private String extractVulnerabilityFromSingleMessage(String text) {
        if (text == null) return null;
        String lower = text.toLowerCase(Locale.ROOT);
        List<String> detected = new ArrayList<>();

        if (lower.contains("child") || lower.contains("children") || lower.contains("baby") ||
                lower.contains("बच्चा") || lower.contains("बच्चे") || lower.contains("छोट बच्चा")) {
            detected.add("Citizen reported children in household");
        }
        if (lower.contains("elderly") || lower.contains("senior") || lower.contains("old") ||
                lower.contains("बुजुर्ग") || lower.contains("वृद्ध") || lower.contains("बूढ़े")) {
            detected.add("Citizen reported elderly family members");
        }
        if (lower.contains("wheelchair") || lower.contains("disabled") || lower.contains("handicap") ||
                lower.contains("व्हीलचेयर") || lower.contains("व्हील चेयर") ||
                lower.contains("दिव्यांग") || lower.contains("चलने में असमर्थ")) {
            detected.add("Citizen reported accessibility / mobility needs");
        }

        return detected.isEmpty() ? null : String.join(", ", detected);
    }

    private String extractCorrection(String message, String existingCorrection) {
        if (message == null) return existingCorrection;
        String lower = message.toLowerCase(Locale.ROOT);
        if (lower.contains("sorry") || lower.contains("actually") || lower.contains("not in") ||
                lower.contains("गलती") || lower.contains("गलत") || lower.contains("यहाँ नहीं") ||
                lower.contains("बल्कि")) {
            return message.trim();
        }
        return existingCorrection;
    }
}
