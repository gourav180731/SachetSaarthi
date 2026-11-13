package in.sachetsaarthi.ai.retrieval;

import in.sachetsaarthi.ai.config.AiProperties;
import in.sachetsaarthi.ai.intent.Intent;
import in.sachetsaarthi.knowledge.retrieval.KnowledgeRetrievalService;
import in.sachetsaarthi.knowledge.retrieval.KnowledgeRetrievalService.KnowledgeRetrievalResult;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
public class RagKnowledgeRetriever {

    private final KnowledgeRetrievalService retrievalService;
    private final AiProperties props;

    public RagKnowledgeRetriever(KnowledgeRetrievalService retrievalService, AiProperties props) {
        this.retrievalService = retrievalService;
        this.props = props;
    }

    public List<KnowledgeRetrievalResult> retrieve(String query, String languageCode, String category) {
        try {
            List<KnowledgeRetrievalResult> results = retrievalService.search(query, languageCode, category, props.getRetrievalTopK());
            if (results.isEmpty() && languageCode != null) {
                // Fallback: retry without language filter to avoid losing relevant knowledge.
                results = retrievalService.search(query, null, category, props.getRetrievalTopK());
            }
            return results;
        } catch (Exception e) {
            return List.of();
        }
    }

    public static String categoryFromIntent(Intent intent) {
        if (intent == null) return null;
        return switch (intent) {
            case FLOOD_GUIDANCE -> "FLOOD";
            case LANDSLIDE_GUIDANCE -> "LANDSLIDE";
            case EARTHQUAKE_GUIDANCE -> "EARTHQUAKE";
            case FIRE_GUIDANCE -> "FIRE";
            case CYCLONE_GUIDANCE -> "CYCLONE";
            default -> null;
        };
    }
}