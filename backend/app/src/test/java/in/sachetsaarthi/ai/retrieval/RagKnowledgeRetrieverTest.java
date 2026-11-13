package in.sachetsaarthi.ai.retrieval;

import in.sachetsaarthi.ai.config.AiProperties;
import in.sachetsaarthi.ai.intent.Intent;
import in.sachetsaarthi.knowledge.retrieval.KnowledgeRetrievalService;
import in.sachetsaarthi.knowledge.retrieval.KnowledgeRetrievalService.KnowledgeRetrievalResult;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class RagKnowledgeRetrieverTest {

    @Mock
    private KnowledgeRetrievalService retrievalService;

    private RagKnowledgeRetriever retriever;
    private AiProperties props;

    @BeforeEach
    void setUp() {
        props = new AiProperties();
        props.setRetrievalTopK(3);
        retriever = new RagKnowledgeRetriever(retrievalService, props);
    }

    @Test
    void mapsIntentsToDisasterCategories() {
        assertThat(RagKnowledgeRetriever.categoryFromIntent(Intent.FLOOD_GUIDANCE)).isEqualTo("FLOOD");
        assertThat(RagKnowledgeRetriever.categoryFromIntent(Intent.LANDSLIDE_GUIDANCE)).isEqualTo("LANDSLIDE");
        assertThat(RagKnowledgeRetriever.categoryFromIntent(Intent.EARTHQUAKE_GUIDANCE)).isEqualTo("EARTHQUAKE");
        assertThat(RagKnowledgeRetriever.categoryFromIntent(Intent.FIRE_GUIDANCE)).isEqualTo("FIRE");
        assertThat(RagKnowledgeRetriever.categoryFromIntent(Intent.CYCLONE_GUIDANCE)).isEqualTo("CYCLONE");
        assertThat(RagKnowledgeRetriever.categoryFromIntent(Intent.GENERAL_EMERGENCY_INFORMATION)).isNull();
    }

    @Test
    void retrievesWithLanguageAndCategory() {
        KnowledgeRetrievalResult mockResult = new KnowledgeRetrievalResult(
                UUID.randomUUID(), UUID.randomUUID(), UUID.randomUUID(),
                "Flood advisory text", 1, "Section A", "Flood Manual", "en", "FLOOD", 1.0, "keyword"
        );
        when(retrievalService.search("flood", "en", "FLOOD", 3)).thenReturn(List.of(mockResult));

        List<KnowledgeRetrievalResult> results = retriever.retrieve("flood", "en", "FLOOD");
        assertThat(results).hasSize(1);
        assertThat(results.get(0).documentTitle()).isEqualTo("Flood Manual");
    }

    @Test
    void fallsBackToNullLanguageIfSpecificLanguageEmpty() {
        KnowledgeRetrievalResult mockResult = new KnowledgeRetrievalResult(
                UUID.randomUUID(), UUID.randomUUID(), UUID.randomUUID(),
                "Flood advisory text", 1, "Section A", "Flood Manual", "en", "FLOOD", 1.0, "keyword"
        );
        when(retrievalService.search("flood", "mai", "FLOOD", 3)).thenReturn(List.of());
        when(retrievalService.search("flood", null, "FLOOD", 3)).thenReturn(List.of(mockResult));

        List<KnowledgeRetrievalResult> results = retriever.retrieve("flood", "mai", "FLOOD");
        assertThat(results).hasSize(1);
        verify(retrievalService).search("flood", null, "FLOOD", 3);
    }
}
