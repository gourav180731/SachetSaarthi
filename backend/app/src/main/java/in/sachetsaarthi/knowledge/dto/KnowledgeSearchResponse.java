package in.sachetsaarthi.knowledge.dto;

import in.sachetsaarthi.knowledge.retrieval.KnowledgeRetrievalService.KnowledgeRetrievalResult;

import java.util.List;
import java.util.UUID;

/**
 * Response for a knowledge search.
 */
public record KnowledgeSearchResponse(
        int totalResults,
        List<SearchResult> results
) {
    public record SearchResult(
            UUID chunkId,
            UUID documentId,
            String documentTitle,
            String text,
            Integer pageNumber,
            String sectionHeading,
            String language,
            String disasterType,
            double score,
            String matchType
    ) {
        static SearchResult from(KnowledgeRetrievalResult r) {
            return new SearchResult(r.chunkId(), r.documentId(), r.documentTitle(), r.text(),
                    r.pageNumber(), r.sectionHeading(), r.language(), r.disasterType(), r.score(), r.matchType());
        }
    }

    public static KnowledgeSearchResponse from(List<KnowledgeRetrievalResult> results) {
        List<SearchResult> mapped = results.stream().map(SearchResult::from).toList();
        return new KnowledgeSearchResponse(mapped.size(), mapped);
    }
}
