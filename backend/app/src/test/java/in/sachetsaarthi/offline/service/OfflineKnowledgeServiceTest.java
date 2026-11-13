package in.sachetsaarthi.offline.service;

import com.fasterxml.jackson.databind.ObjectMapper;
import in.sachetsaarthi.offline.domain.AnswerCard;
import in.sachetsaarthi.offline.domain.OfflineKnowledgeMatch;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

@DisplayName("Verified Offline Emergency Knowledge Base Retrieval Tests")
class OfflineKnowledgeServiceTest {

    private OfflineKnowledgeService service;

    @BeforeEach
    void setUp() {
        service = new OfflineKnowledgeService(new ObjectMapper());
        service.initialize();
    }

    @Test
    @DisplayName("Loads complete 20 curated offline emergency answer cards")
    void loadsAllCards() {
        assertEquals(20, service.getCardCount(), "Should load exactly 20 verified answer cards");
        assertEquals("2026.11-rc1", service.getKnowledgeVersion(), "Should match manifest version");
    }

    @Test
    @DisplayName("Layer 1 Deterministic: English flood question matches exact card")
    void layer1DeterministicEnglishFlood() {
        OfflineKnowledgeMatch match = service.findBestAnswer(
                "What should I do if floodwater is entering my home?",
                "en",
                "FLOOD",
                false
        );
        assertTrue(match.hasMatch());
        assertEquals("CARD-FLOOD-DURING-01", match.card().cardId());
        assertEquals("LAYER_1_DETERMINISTIC", match.matchLayer());
        assertTrue(match.score() >= 0.85);
        assertNotNull(match.answerText());
        assertTrue(match.answerText().contains("Immediate Evacuation"));
        assertFalse(match.steps().isEmpty());
    }

    @Test
    @DisplayName("Layer 1 Deterministic: Hindi flood question matches exact card in Hindi")
    void layer1DeterministicHindiFlood() {
        OfflineKnowledgeMatch match = service.findBestAnswer(
                "यदि घर में बाढ़ का पानी घुस रहा हो तो क्या करें?",
                "hi",
                "FLOOD",
                false
        );
        assertTrue(match.hasMatch());
        assertEquals("CARD-FLOOD-DURING-01", match.card().cardId());
        assertEquals("LAYER_1_DETERMINISTIC", match.matchLayer());
        assertTrue(match.answerText().contains("सुरक्षा"));
    }

    @Test
    @DisplayName("Layer 1 Deterministic: Maithili flood question matches exact card in Maithili")
    void layer1DeterministicMaithiliFlood() {
        OfflineKnowledgeMatch match = service.findBestAnswer(
                "जौं घर मे बाढ़िक पानि पसि रहल अछि तऽ की करू?",
                "mai",
                "FLOOD",
                false
        );
        assertTrue(match.hasMatch());
        assertEquals("CARD-FLOOD-DURING-01", match.card().cardId());
        assertEquals("LAYER_1_DETERMINISTIC", match.matchLayer());
        assertTrue(match.answerText().contains("ऊंच ठाम"));
    }

    @Test
    @DisplayName("Layer 1 Deterministic: Earthquake Drop, Cover, Hold On")
    void layer1DeterministicEarthquake() {
        OfflineKnowledgeMatch match = service.findBestAnswer(
                "What should I do during an earthquake inside a building?",
                "en",
                "EARTHQUAKE",
                false
        );
        assertTrue(match.hasMatch());
        assertEquals("CARD-EARTHQUAKE-INDOORS-01", match.card().cardId());
        assertEquals("LAYER_1_DETERMINISTIC", match.matchLayer());
        assertTrue(match.answerText().toLowerCase().contains("drop"));
    }

    @Test
    @DisplayName("Layer 2 Lexical: Hindi synonym 'bhuchal' matches Earthquake card")
    void layer2LexicalSynonymBhuchal() {
        OfflineKnowledgeMatch match = service.findBestAnswer(
                "घर में भूचाल आ गया है क्या करें",
                "hi",
                null,
                false
        );
        assertTrue(match.hasMatch());
        assertEquals("CARD-EARTHQUAKE-INDOORS-01", match.card().cardId());
        assertTrue(match.score() >= 0.25);
    }

    @Test
    @DisplayName("Layer 2 Lexical: Lightning thunderbolt outside safety")
    void layer2LexicalLightning() {
        OfflineKnowledgeMatch match = service.findBestAnswer(
                "Caught outside during severe thunder and lightning storm",
                "en",
                "LIGHTNING",
                false
        );
        assertTrue(match.hasMatch());
        assertEquals("CARD-LIGHTNING-OUTDOORS-01", match.card().cardId());
    }

    @Test
    @DisplayName("Layer 5 Safe Abstention: Live road status query is detected and rejected without fabrication")
    void liveRoadStatusAbstention() {
        String query = "Is NH 28 highway open or closed due to flood?";
        assertTrue(service.isLiveFactQuery(query));

        OfflineKnowledgeMatch match = service.findBestAnswer(query, "en", "FLOOD", false);
        assertTrue(match.hasMatch());
        assertEquals("CARD-OFFLINE-LIVE-FACT-01", match.card().cardId());
        assertTrue(match.isLiveFactAbstention());
        assertTrue(match.answerText().contains("CANNOT access real-time") || match.answerText().contains("offline"));
    }

    @Test
    @DisplayName("Layer 5 Safe Abstention: River gauge height query is detected and rejected without fabrication")
    void liveRiverGaugeAbstention() {
        String query = "What is the water level of Kosi river right now?";
        assertTrue(service.isLiveFactQuery(query));

        OfflineKnowledgeMatch match = service.findBestAnswer(query, "en", "FLOOD", false);
        assertTrue(match.hasMatch());
        assertEquals("CARD-OFFLINE-LIVE-FACT-01", match.card().cardId());
        assertTrue(match.isLiveFactAbstention());
    }

    @Test
    @DisplayName("Voice answer selection returns short spoken text under 40 words")
    void voiceAnswerSelection() {
        OfflineKnowledgeMatch textMatch = service.findBestAnswer(
                "What should I do if floodwater is entering my home?",
                "en",
                "FLOOD",
                false
        );
        OfflineKnowledgeMatch voiceMatch = service.findBestAnswer(
                "What should I do if floodwater is entering my home?",
                "en",
                "FLOOD",
                true
        );

        assertTrue(textMatch.answerText().length() > voiceMatch.answerText().length(),
                "Text answer should be more detailed than concise voice answer");
        int wordCount = voiceMatch.answerText().split("\\s+").length;
        assertTrue(wordCount < 40, "Voice answer should be under 40 words for clear speech synthesis");
    }

    @Test
    @DisplayName("Emergency 112 and Panic First Aid cards match reliably")
    void crossCuttingCards() {
        OfflineKnowledgeMatch helplineMatch = service.findBestAnswer("Emergency helpline number", "en", null, false);
        assertTrue(helplineMatch.hasMatch());
        assertEquals("CARD-EMERGENCY-BASICS-112-01", helplineMatch.card().cardId());

        OfflineKnowledgeMatch panicMatch = service.findBestAnswer("I am having a panic attack and cannot breathe", "en", null, false);
        assertTrue(panicMatch.hasMatch());
        assertEquals("CARD-PANIC-PSYCH-01", panicMatch.card().cardId());
    }
}
