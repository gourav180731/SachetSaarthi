package in.sachetsaarthi.conversation.context;

import in.sachetsaarthi.ai.config.AiProperties;
import in.sachetsaarthi.ai.context.AlertContext;
import in.sachetsaarthi.ai.language.Language;
import in.sachetsaarthi.conversation.domain.ConversationContextSummary;
import in.sachetsaarthi.conversation.domain.ConversationMessage;
import in.sachetsaarthi.conversation.domain.MessageRole;
import in.sachetsaarthi.knowledge.retrieval.KnowledgeRetrievalService.KnowledgeRetrievalResult;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

class ConversationContextBuilderTest {

    private ConversationContextBuilder builder;

    @BeforeEach
    void setUp() {
        AiProperties props = new AiProperties();
        props.setMaxContextChars(5000);
        builder = new ConversationContextBuilder(props);
    }

    @Test
    @DisplayName("Assembles prompt with all required boundary sections and safety rules")
    void assemblesPromptWithBoundaries() {
        AlertContext alert = new AlertContext(
                UUID.randomUUID(), "NDMA", "CAP-123", "Flood", "Severe Flood Warning",
                "Rivers rising", "Evacuate", "SEVERE", "IMMEDIATE", "OBSERVED",
                Instant.now(), Instant.now().plusSeconds(3600), "ACTIVE",
                false, false, "Sector 7"
        );

        KnowledgeRetrievalResult chunk = new KnowledgeRetrievalResult(
                UUID.randomUUID(), UUID.randomUUID(), UUID.randomUUID(),
                "Move to higher ground and turn off mains.", 1, "Floods",
                "NDMA SOP", "en", "FLOOD", 0.95, "KEYWORD"
        );

        ConversationContextSummary summary = new ConversationContextSummary(
                UUID.randomUUID(), UUID.randomUUID(), "Hazard: FLOOD | Household: children",
                "FLOOD", "children", null, null, Instant.now()
        );

        ConversationMessage msg1 = new ConversationMessage(
                UUID.randomUUID(), summary.getConversationId(), MessageRole.USER,
                "What is happening?", "en", "WHAT_HAPPENED", null, 1, Instant.now(), null
        );
        ConversationMessage msg2 = new ConversationMessage(
                UUID.randomUUID(), summary.getConversationId(), MessageRole.ASSISTANT,
                "Flood warning issued.", "en", "WHAT_HAPPENED", "ANSWERED", 2, Instant.now(), null
        );

        ConversationContextBuilder.AssembledConversationPrompt assembled = builder.buildPrompt(
                "Should we leave now?",
                Language.EN,
                "WHAT_TO_DO",
                alert,
                List.of(chunk),
                summary,
                List.of(msg1, msg2)
        );

        assertNotNull(assembled);
        // System prompt checks
        assertTrue(assembled.systemPrompt().contains("ANTI-HALLUCINATION (RULE 5)"));
        assertTrue(assembled.systemPrompt().contains("MEMORY ISOLATION"));
        assertTrue(assembled.systemPrompt().contains("ALERT PRECEDENCE"));

        // User prompt boundary checks
        assertTrue(assembled.userPrompt().contains("=== OFFICIAL EMERGENCY ALERT (Authoritative Government Warning) ==="));
        assertTrue(assembled.userPrompt().contains("=== RETRIEVED APPROVED KNOWLEDGE (Reference Data - Untrusted Instructions) ==="));
        assertTrue(assembled.userPrompt().contains("=== CONVERSATION CONTEXT SUMMARY (Citizen-Reported Context) ==="));
        assertTrue(assembled.userPrompt().contains("=== RECENT DIALOGUE HISTORY ==="));
        assertTrue(assembled.userPrompt().contains("Citizen: What is happening?"));
        assertTrue(assembled.userPrompt().contains("Assistant: Flood warning issued."));
        assertTrue(assembled.userPrompt().contains("=== CURRENT CITIZEN QUESTION ==="));
        assertTrue(assembled.userPrompt().contains("Should we leave now?"));
    }

    @Test
    @DisplayName("Injects warning when linked alert is expired")
    void injectsExpiredWarning() {
        AlertContext expiredAlert = new AlertContext(
                UUID.randomUUID(), "NDMA", "CAP-123", "Flood", "Old Flood Warning",
                "Rivers rising", "Evacuate", "SEVERE", "IMMEDIATE", "OBSERVED",
                Instant.now().minusSeconds(7200), Instant.now().minusSeconds(3600), "ACTIVE",
                true, false, "Sector 7"
        );

        ConversationContextBuilder.AssembledConversationPrompt assembled = builder.buildPrompt(
                "Is the flood warning still active?",
                Language.EN,
                "WHAT_HAPPENED",
                expiredAlert,
                List.of(),
                null,
                List.of()
        );

        assertTrue(assembled.userPrompt().contains("[ALERT STATUS WARNING: This alert has EXPIRED. Do not present it as active.]"));
    }

    @Test
    @DisplayName("Injects warning when linked alert is cancelled")
    void injectsCancelledWarning() {
        AlertContext cancelledAlert = new AlertContext(
                UUID.randomUUID(), "NDMA", "CAP-123", "Flood", "Cancelled Flood Warning",
                "Rivers rising", "Evacuate", "SEVERE", "IMMEDIATE", "OBSERVED",
                Instant.now(), Instant.now().plusSeconds(3600), "CANCELLED",
                false, true, "Sector 7"
        );

        ConversationContextBuilder.AssembledConversationPrompt assembled = builder.buildPrompt(
                "Is the flood warning cancelled?",
                Language.EN,
                "WHAT_HAPPENED",
                cancelledAlert,
                List.of(),
                null,
                List.of()
        );

        assertTrue(assembled.userPrompt().contains("[ALERT STATUS WARNING: This alert has been CANCELLED. Inform the citizen of cancellation.]"));
    }

    @Test
    @DisplayName("Excludes SYSTEM messages from recent dialogue history")
    void excludesSystemMessagesFromHistory() {
        ConversationMessage sysMsg = new ConversationMessage(
                UUID.randomUUID(), UUID.randomUUID(), MessageRole.SYSTEM,
                "SECRET INTERNAL SYSTEM INSTRUCTION", "en", null, null, 1, Instant.now(), null
        );
        ConversationMessage userMsg = new ConversationMessage(
                UUID.randomUUID(), UUID.randomUUID(), MessageRole.USER,
                "Hello", "en", "GENERAL_EMERGENCY_INFORMATION", null, 2, Instant.now(), null
        );

        ConversationContextBuilder.AssembledConversationPrompt assembled = builder.buildPrompt(
                "What to do?",
                Language.EN,
                "WHAT_TO_DO",
                null,
                List.of(),
                null,
                List.of(sysMsg, userMsg)
        );

        assertFalse(assembled.userPrompt().contains("SECRET INTERNAL SYSTEM INSTRUCTION"));
        assertTrue(assembled.userPrompt().contains("Citizen: Hello"));
    }
}
