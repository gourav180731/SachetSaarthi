package in.sachetsaarthi.offline.domain;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;
import java.util.List;
import java.util.Map;

@JsonIgnoreProperties(ignoreUnknown = true)
public record AnswerCard(
        @JsonProperty("card_id") String cardId,
        @JsonProperty("hazard") String hazard,
        @JsonProperty("intent") String intent,
        @JsonProperty("phase") String phase,
        @JsonProperty("canonical_question") String canonicalQuestion,
        @JsonProperty("variants") Map<String, List<String>> variants,
        @JsonProperty("answer_short") Map<String, String> answerShort,
        @JsonProperty("answer_detailed") Map<String, String> answerDetailed,
        @JsonProperty("steps") Map<String, List<String>> steps,
        @JsonProperty("critical_warnings") Map<String, String> criticalWarnings,
        @JsonProperty("do_not_say") List<String> doNotSay,
        @JsonProperty("escalation_rule") EscalationRule escalationRule,
        @JsonProperty("source_refs") List<SourceRef> sourceRefs,
        @JsonProperty("approval_status") String approvalStatus,
        @JsonProperty("review_info") ReviewInfo reviewInfo
) {
    @JsonIgnoreProperties(ignoreUnknown = true)
    public record EscalationRule(
            @JsonProperty("required") boolean required,
            @JsonProperty("trigger") String trigger,
            @JsonProperty("contact") String contact,
            @JsonProperty("authority") String authority
    ) {}

    @JsonIgnoreProperties(ignoreUnknown = true)
    public record SourceRef(
            @JsonProperty("source_id") String sourceId,
            @JsonProperty("title") String title,
            @JsonProperty("authority") String authority,
            @JsonProperty("section") String section,
            @JsonProperty("page") Integer page,
            @JsonProperty("url") String url
    ) {}

    @JsonIgnoreProperties(ignoreUnknown = true)
    public record ReviewInfo(
            @JsonProperty("reviewer") String reviewer,
            @JsonProperty("reviewed_at") String reviewedAt,
            @JsonProperty("valid_until") String validUntil,
            @JsonProperty("native_speaker_reviewed_en") boolean nativeSpeakerReviewedEn,
            @JsonProperty("native_speaker_reviewed_hi") boolean nativeSpeakerReviewedHi,
            @JsonProperty("native_speaker_reviewed_mai") boolean nativeSpeakerReviewedMai
    ) {}
}
