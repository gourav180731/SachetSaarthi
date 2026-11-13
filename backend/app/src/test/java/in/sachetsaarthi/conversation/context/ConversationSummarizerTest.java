package in.sachetsaarthi.conversation.context;

import in.sachetsaarthi.ai.intent.Intent;
import in.sachetsaarthi.conversation.domain.ConversationContextSummary;
import in.sachetsaarthi.conversation.repository.ConversationContextRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;

import java.time.Instant;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

class ConversationSummarizerTest {

    private ConversationContextRepository contextRepository;
    private ConversationSummarizer summarizer;

    @BeforeEach
    void setUp() {
        contextRepository = Mockito.mock(ConversationContextRepository.class);
        summarizer = new ConversationSummarizer(contextRepository);
    }

    @Test
    @DisplayName("Detects flood hazard and child vulnerability in Hindi and English")
    void detectsHazardAndVulnerability() {
        UUID convId = UUID.randomUUID();
        when(contextRepository.findByConversationId(convId)).thenReturn(Optional.empty());
        when(contextRepository.save(any(ConversationContextSummary.class))).thenAnswer(inv -> inv.getArgument(0));

        ConversationContextSummary summary = summarizer.updateContext(
                convId,
                List.of(),
                Intent.FLOOD_GUIDANCE,
                "There is flooding near my house, and I have small children with me."
        );

        assertNotNull(summary);
        assertEquals("FLOOD", summary.getCurrentHazard());
        assertNotNull(summary.getVulnerabilityInfo());
        assertTrue(summary.getVulnerabilityInfo().contains("children in household"));
        assertTrue(summary.getContextSummary().contains("Hazard: FLOOD"));
        assertTrue(summary.getContextSummary().contains("children in household"));
    }

    @Test
    @DisplayName("Extracts elderly and mobility assistance needs across turns")
    void detectsElderlyAndMobility() {
        UUID convId = UUID.randomUUID();
        ConversationContextSummary existing = new ConversationContextSummary(
                UUID.randomUUID(), convId, "Hazard: FLOOD", "FLOOD", null, null, null, Instant.now()
        );
        when(contextRepository.findByConversationId(convId)).thenReturn(Optional.of(existing));
        when(contextRepository.save(any(ConversationContextSummary.class))).thenAnswer(inv -> inv.getArgument(0));

        ConversationContextSummary summary = summarizer.updateContext(
                convId,
                List.of(),
                Intent.ELDERLY_SAFETY,
                "मेरे साथ एक बुजुर्ग व्यक्ति हैं जो व्हीलचेयर पर हैं।"
        );

        assertNotNull(summary);
        assertEquals("FLOOD", summary.getCurrentHazard());
        assertTrue(summary.getVulnerabilityInfo().contains("elderly family members"));
        assertTrue(summary.getVulnerabilityInfo().contains("mobility needs"));
    }

    @Test
    @DisplayName("Extracts citizen correction when statement is amended")
    void extractsCorrection() {
        UUID convId = UUID.randomUUID();
        ConversationContextSummary existing = new ConversationContextSummary(
                UUID.randomUUID(), convId, "Hazard: FLOOD", "FLOOD", null, null, null, Instant.now()
        );
        when(contextRepository.findByConversationId(convId)).thenReturn(Optional.of(existing));
        when(contextRepository.save(any(ConversationContextSummary.class))).thenAnswer(inv -> inv.getArgument(0));

        ConversationContextSummary summary = summarizer.updateContext(
                convId,
                List.of(),
                Intent.WHAT_TO_DO,
                "Sorry, we are actually on the 2nd floor, not the ground floor."
        );

        assertNotNull(summary.getLastCorrectedInfo());
        assertTrue(summary.getLastCorrectedInfo().contains("2nd floor"));
        assertTrue(summary.getContextSummary().contains("Latest Citizen Correction:"));
    }

    @Test
    @DisplayName("Detects topic switch from Flood to Fire and resets old hazard")
    void detectsTopicSwitch() {
        UUID convId = UUID.randomUUID();
        ConversationContextSummary existing = new ConversationContextSummary(
                UUID.randomUUID(), convId, "Hazard: FLOOD", "FLOOD", "children", null, null, Instant.now()
        );
        when(contextRepository.findByConversationId(convId)).thenReturn(Optional.of(existing));
        when(contextRepository.save(any(ConversationContextSummary.class))).thenAnswer(inv -> inv.getArgument(0));

        ConversationContextSummary summary = summarizer.updateContext(
                convId,
                List.of(),
                Intent.FIRE_GUIDANCE,
                "There is also a fire outbreak in the building!"
        );

        assertEquals("FIRE", summary.getCurrentHazard());
        assertTrue(summary.getContextSummary().contains("Hazard: FIRE"));
    }
}
