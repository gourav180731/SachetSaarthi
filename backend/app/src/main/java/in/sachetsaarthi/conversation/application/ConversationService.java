package in.sachetsaarthi.conversation.application;

import in.sachetsaarthi.ai.config.AiProperties;
import in.sachetsaarthi.ai.context.AlertContext;
import in.sachetsaarthi.ai.context.AlertContextResolver;
import in.sachetsaarthi.ai.dto.AlertContextResponse;
import in.sachetsaarthi.ai.dto.SourceResponse;
import in.sachetsaarthi.ai.intent.Intent;
import in.sachetsaarthi.ai.intent.IntentClassifier;
import in.sachetsaarthi.ai.language.Language;
import in.sachetsaarthi.ai.language.LanguageDetector;
import in.sachetsaarthi.ai.llm.LlmModelDescriptor;
import in.sachetsaarthi.ai.llm.LlmRequest;
import in.sachetsaarthi.ai.llm.LlmResponse;
import in.sachetsaarthi.ai.llm.LlmService;
import in.sachetsaarthi.ai.question.ProcessedQuestion;
import in.sachetsaarthi.ai.question.QuestionProcessor;
import in.sachetsaarthi.ai.retrieval.RagKnowledgeRetriever;
import in.sachetsaarthi.ai.validation.ResponseValidator;
import in.sachetsaarthi.conversation.context.ConversationContextBuilder;
import in.sachetsaarthi.conversation.context.ConversationSummarizer;
import in.sachetsaarthi.conversation.domain.ConversationContextSummary;
import in.sachetsaarthi.conversation.domain.ConversationMessage;
import in.sachetsaarthi.conversation.domain.ConversationSession;
import in.sachetsaarthi.conversation.domain.ConversationStatus;
import in.sachetsaarthi.conversation.domain.MessageRole;
import in.sachetsaarthi.conversation.dto.ConversationDetailsResponse;
import in.sachetsaarthi.conversation.dto.ConversationMessageResponse;
import in.sachetsaarthi.conversation.dto.CreateConversationRequest;
import in.sachetsaarthi.conversation.dto.CreateConversationResponse;
import in.sachetsaarthi.conversation.dto.MessageHistoryResponse;
import in.sachetsaarthi.conversation.dto.SendMessageRequest;
import in.sachetsaarthi.conversation.dto.UpdateLanguageRequest;
import in.sachetsaarthi.conversation.repository.ConversationMessageRepository;
import in.sachetsaarthi.conversation.repository.ConversationSessionRepository;
import in.sachetsaarthi.knowledge.retrieval.KnowledgeRetrievalService.KnowledgeRetrievalResult;
import in.sachetsaarthi.offline.domain.AnswerCard;
import in.sachetsaarthi.offline.domain.OfflineKnowledgeMatch;
import in.sachetsaarthi.offline.service.OfflineKnowledgeService;
import in.sachetsaarthi.safety.EmergencySafetyEngine;
import java.util.Map;
import java.util.Set;
import in.sachetsaarthi.safety.domain.EmergencyCategory;
import in.sachetsaarthi.safety.domain.SafetyContext;
import in.sachetsaarthi.safety.domain.SafetyEvaluationResult;
import in.sachetsaarthi.safety.domain.SafetyViolationType;
import in.sachetsaarthi.safety.domain.VulnerabilityFlag;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import java.util.UUID;

/**
 * Core application service orchestrating multi-turn conversation sessions,
 * context assembly, official alert continuity, and safe grounded RAG responses.
 */
@Service
public class ConversationService {

    private static final Logger log = LoggerFactory.getLogger(ConversationService.class);

    private final ConversationSessionManager sessionManager;
    private final ConversationSessionRepository sessionRepository;
    private final ConversationMessageRepository messageRepository;
    private final ConversationSummarizer summarizer;
    private final ConversationContextBuilder contextBuilder;
    private final QuestionProcessor questionProcessor;
    private final LanguageDetector languageDetector;
    private final IntentClassifier intentClassifier;
    private final AlertContextResolver alertContextResolver;
    private final RagKnowledgeRetriever retriever;
    private final LlmService llmService;
    private final ResponseValidator responseValidator;
    private final EmergencySafetyEngine safetyEngine;
    private final OfflineKnowledgeService offlineKnowledgeService;
    private final AiProperties props;

    public ConversationService(
            ConversationSessionManager sessionManager,
            ConversationSessionRepository sessionRepository,
            ConversationMessageRepository messageRepository,
            ConversationSummarizer summarizer,
            ConversationContextBuilder contextBuilder,
            QuestionProcessor questionProcessor,
            LanguageDetector languageDetector,
            IntentClassifier intentClassifier,
            AlertContextResolver alertContextResolver,
            RagKnowledgeRetriever retriever,
            LlmService llmService,
            ResponseValidator responseValidator,
            AiProperties props) {
        this(sessionManager, sessionRepository, messageRepository, summarizer, contextBuilder,
                questionProcessor, languageDetector, intentClassifier, alertContextResolver,
                retriever, llmService, responseValidator, null, null, props);
    }

    public ConversationService(
            ConversationSessionManager sessionManager,
            ConversationSessionRepository sessionRepository,
            ConversationMessageRepository messageRepository,
            ConversationSummarizer summarizer,
            ConversationContextBuilder contextBuilder,
            QuestionProcessor questionProcessor,
            LanguageDetector languageDetector,
            IntentClassifier intentClassifier,
            AlertContextResolver alertContextResolver,
            RagKnowledgeRetriever retriever,
            LlmService llmService,
            ResponseValidator responseValidator,
            EmergencySafetyEngine safetyEngine,
            AiProperties props) {
        this(sessionManager, sessionRepository, messageRepository, summarizer, contextBuilder,
                questionProcessor, languageDetector, intentClassifier, alertContextResolver,
                retriever, llmService, responseValidator, safetyEngine, null, props);
    }

    @Autowired
    public ConversationService(
            ConversationSessionManager sessionManager,
            ConversationSessionRepository sessionRepository,
            ConversationMessageRepository messageRepository,
            ConversationSummarizer summarizer,
            ConversationContextBuilder contextBuilder,
            QuestionProcessor questionProcessor,
            LanguageDetector languageDetector,
            IntentClassifier intentClassifier,
            AlertContextResolver alertContextResolver,
            RagKnowledgeRetriever retriever,
            LlmService llmService,
            ResponseValidator responseValidator,
            @Autowired(required = false) EmergencySafetyEngine safetyEngine,
            @Autowired(required = false) OfflineKnowledgeService offlineKnowledgeService,
            AiProperties props) {
        this.sessionManager = sessionManager;
        this.sessionRepository = sessionRepository;
        this.messageRepository = messageRepository;
        this.summarizer = summarizer;
        this.contextBuilder = contextBuilder;
        this.questionProcessor = questionProcessor;
        this.languageDetector = languageDetector;
        this.intentClassifier = intentClassifier;
        this.alertContextResolver = alertContextResolver;
        this.retriever = retriever;
        this.llmService = llmService;
        this.responseValidator = responseValidator;
        this.safetyEngine = safetyEngine;
        this.offlineKnowledgeService = offlineKnowledgeService;
        this.props = props;
    }

    /**
     * Creates a new persistent conversation session with a cryptographically secure ownership token.
     */
    @Transactional
    public CreateConversationResponse createConversation(CreateConversationRequest request) {
        String lang = (request != null && request.preferredLanguage() != null) ? request.preferredLanguage() : "en";
        UUID alertId = (request != null) ? request.alertId() : null;
        String meta = (request != null) ? request.metadata() : null;

        ConversationSessionManager.SessionCreationResult result = sessionManager.createSession(lang, alertId, meta);
        ConversationSession session = result.session();

        log.info("Created conversation session: id={}, alertId={}, lang={}",
                session.getId(), session.getLinkedAlertId(), session.getPreferredLanguage());

        return new CreateConversationResponse(
                session.getId(),
                result.rawToken(),
                session.getStatus(),
                session.getPreferredLanguage(),
                session.getLinkedAlertId(),
                session.getCreatedAt(),
                session.getExpiresAt()
        );
    }

    /**
     * Processes an incoming message in an active conversation session.
     */
    @Transactional
    public ConversationMessageResponse sendMessage(UUID conversationId, String rawToken, SendMessageRequest request) {
        ConversationSession session = sessionManager.getSessionForMessage(conversationId, rawToken);
        List<String> limitations = new ArrayList<>();

        // 1. Question processing & Unicode normalization
        String requestedLanguage = (request.preferredLanguage() != null && !request.preferredLanguage().isBlank())
                ? request.preferredLanguage() : session.getPreferredLanguage();
        ProcessedQuestion pq = questionProcessor.process(request.message(), session.getLinkedAlertId(), requestedLanguage);

        Language activeLanguage = pq.language();
        if (activeLanguage == Language.UNKNOWN) {
            activeLanguage = Language.fromCode(session.getPreferredLanguage());
        }

        if (activeLanguage == Language.MA) {
            limitations.add("Maithili language generation is experimental; verify critical instructions with official emergency authorities.");
        }

        // 2. Alert context revalidation on every turn
        AlertContext alertContext = null;
        UUID alertId = session.getLinkedAlertId();
        if (alertId != null) {
            if (!alertContextResolver.exists(alertId)) {
                limitations.add("Referenced alert could not be verified in official records.");
            } else {
                alertContext = alertContextResolver.resolve(alertId);
                if (alertContext != null && alertContext.expired()) {
                    limitations.add("The referenced alert has expired. Official warning is no longer active.");
                }
                if (alertContext != null && alertContext.cancelled()) {
                    limitations.add("The referenced alert has been officially cancelled.");
                }
            }
        }

        // 3. Knowledge retrieval
        String langCode = (activeLanguage == Language.UNKNOWN) ? null : activeLanguage.code();
        String category = RagKnowledgeRetriever.categoryFromIntent(pq.intent());
        List<KnowledgeRetrievalResult> retrieved = new ArrayList<>(retriever.retrieve(pq.normalizedQuestion(), langCode, category));

        // Consult verified offline emergency knowledge base
        OfflineKnowledgeMatch offlineMatch = (offlineKnowledgeService != null)
                ? offlineKnowledgeService.findBestAnswer(pq.normalizedQuestion(), activeLanguage.code(), category, false)
                : null;

        // If database retrieval returned no chunks, enrich with offline verified answer card if matched
        if (retrieved.isEmpty() && offlineMatch != null && offlineMatch.hasMatch() && offlineMatch.card() != null) {
            AnswerCard card = offlineMatch.card();
            String snippet = offlineMatch.answerText() != null ? offlineMatch.answerText() : card.canonicalQuestion();
            retrieved.add(new KnowledgeRetrievalResult(
                    UUID.nameUUIDFromBytes(card.cardId().getBytes(java.nio.charset.StandardCharsets.UTF_8)),
                    UUID.nameUUIDFromBytes("offline-kb".getBytes(java.nio.charset.StandardCharsets.UTF_8)),
                    UUID.nameUUIDFromBytes("v2026.11-rc1".getBytes(java.nio.charset.StandardCharsets.UTF_8)),
                    snippet,
                    1,
                    card.phase() + " - " + card.hazard(),
                    "NDMA Official SOP: " + card.cardId(),
                    activeLanguage.code(),
                    card.hazard(),
                    offlineMatch.score(),
                    offlineMatch.matchLayer()
            ));
        }

        if (retrieved.isEmpty()) {
            limitations.add("No verified knowledge source was found for this question.");
        }

        // 4. Retrieve recent message history
        List<ConversationMessage> recentMessages = messageRepository.findByConversationIdOrderBySequenceNumberAsc(conversationId);

        // 5. Update context summary & memory
        ConversationContextSummary contextSummary = summarizer.updateContext(
                conversationId, recentMessages, pq.intent(), pq.normalizedQuestion());

        // 6. Record USER message in database
        int userSeq = session.getMessageCount() + 1;
        ConversationMessage userMsg = new ConversationMessage(
                UUID.randomUUID(),
                conversationId,
                MessageRole.USER,
                pq.normalizedQuestion(),
                activeLanguage.code(),
                pq.intent().name(),
                null,
                userSeq,
                Instant.now(),
                null
        );
        messageRepository.save(userMsg);
        session.incrementMessageCount();

        // 7. Context assembly with boundary defense
        ConversationContextBuilder.AssembledConversationPrompt assembled = contextBuilder.buildPrompt(
                pq.normalizedQuestion(),
                activeLanguage,
                pq.intent().name(),
                alertContext,
                retrieved,
                contextSummary,
                recentMessages
        );

        // 8. Sovereign LLM Generation & offline fallback
        String answer;
        String groundingStatus;
        String mode = "ONLINE";
        String confidence = "HIGH";
        boolean liveDataAvailable = (alertContext != null && !alertContext.expired());
        String disclosure = null;
        List<String> steps = (offlineMatch != null && offlineMatch.steps() != null) ? offlineMatch.steps() : List.of();
        Map<String, Object> escalation = (offlineMatch != null && offlineMatch.escalation() != null) ? offlineMatch.escalation() : Map.of();
        String knowledgeVersion = (offlineKnowledgeService != null) ? offlineKnowledgeService.getKnowledgeVersion() : "2026.11-rc1";
        String reviewedAt = (offlineMatch != null && offlineMatch.card() != null && offlineMatch.card().reviewInfo() != null)
                ? offlineMatch.card().reviewInfo().reviewedAt()
                : "2026-11-06";

        // Check if query is asking for dynamic live facts (road conditions, river gauge, shelter vacancies)
        if (offlineMatch != null && offlineMatch.isLiveFactAbstention()) {
            answer = offlineMatch.answerText();
            groundingStatus = "ANSWERED";
            mode = "OFFLINE_KB";
            confidence = "HIGH";
            liveDataAvailable = false;
            disclosure = "Live road status, river gauge, and relief shelter vacancies require real-time telemetry and cannot be verified offline. Verified static emergency SOPs provided.";
            limitations.add(disclosure);
        } else if (llmService == null || !llmService.isAvailable()) {
            if (offlineMatch != null && offlineMatch.hasMatch()) {
                answer = offlineMatch.answerText();
                groundingStatus = "ANSWERED";
                mode = "OFFLINE_KB";
                confidence = offlineMatch.score() >= 0.70 ? "HIGH" : (offlineMatch.score() >= 0.35 ? "MEDIUM" : "LOW");
                liveDataAvailable = false;
                disclosure = "Offline Emergency Knowledge Base Active (Saved NDMA Guidelines) • Live warnings unavailable";
                limitations.add(disclosure);
            } else {
                answer = "The system cannot provide a verified AI-generated answer at this time because the language model provider is unavailable. "
                        + "Please refer to the official warning or emergency authority for guidance.";
                groundingStatus = "PROVIDER_UNAVAILABLE";
                mode = "DEGRADED";
                confidence = "LOW";
                liveDataAvailable = false;
                limitations.add("LLM provider unavailable.");
            }
        } else {
            LlmResponse resp = llmService.generate(new LlmRequest(
                    assembled.systemPrompt(),
                    assembled.userPrompt(),
                    props.getLlm().getTemperature(),
                    props.getLlm().getMaxTokens()
            ));

            if (!resp.success() || resp.text() == null || resp.text().isBlank()) {
                if (offlineMatch != null && offlineMatch.hasMatch()) {
                    answer = offlineMatch.answerText();
                    groundingStatus = "ANSWERED";
                    mode = "OFFLINE_KB";
                    confidence = "HIGH";
                    liveDataAvailable = false;
                    disclosure = "Local generative inference timed out; served from verified NDMA offline emergency knowledge base.";
                    limitations.add(disclosure);
                } else {
                    answer = "The system cannot provide a verified answer at this time. Please refer to the official warning or emergency authority.";
                    groundingStatus = "GENERATION_FAILED";
                    mode = "DEGRADED";
                    confidence = "LOW";
                    liveDataAvailable = false;
                    limitations.add("Generation failed: " + (resp.error() == null ? "unknown" : resp.error()));
                }
            } else {
                answer = resp.text().trim();
                mode = "ONLINE";
                confidence = "HIGH";

                // 9. Response validation & Milestone 6 Emergency Safety Engine
                List<String> sourceIds = retrieved.stream().map(r -> r.chunkId().toString()).toList();
                if (safetyEngine != null) {
                    List<String> sourceSnippets = retrieved.stream().map(KnowledgeRetrievalResult::text).toList();
                    EmergencyCategory emergencyCat = EmergencyCategory.fromText(alertContext != null ? alertContext.event() : pq.intent().name());
                    Set<VulnerabilityFlag> vulnFlags = VulnerabilityFlag.extractFromText(
                            (contextSummary != null ? contextSummary.getVulnerabilityInfo() + " " : "") + pq.normalizedQuestion()
                    );

                    SafetyContext safetyContext = new SafetyContext(
                            conversationId,
                            pq.normalizedQuestion(),
                            answer,
                            activeLanguage.code(),
                            emergencyCat,
                            alertContext != null ? alertContext.status() : null,
                            alertContext != null ? alertContext.urgency() : null,
                            alertContext != null ? alertContext.severity() : null,
                            sourceIds,
                            sourceSnippets,
                            vulnFlags
                    );

                    SafetyEvaluationResult safetyResult = safetyEngine.evaluate(safetyContext);
                    if (!safetyResult.approved()) {
                        answer = safetyResult.validatedResponse();
                        groundingStatus = "SAFETY_VIOLATION";
                        limitations.addAll(safetyResult.violationReasons());
                        if (safetyResult.violations().contains(SafetyViolationType.PROMPT_INJECTION)) {
                            limitations.add("Prompt leakage or malicious instruction reflection detected");
                        }
                    } else {
                        answer = safetyResult.validatedResponse();
                        groundingStatus = "ANSWERED";
                        if (safetyResult.requiresEscalation()) {
                            limitations.add("Official emergency escalation advisory attached.");
                        }
                    }
                } else {
                    ResponseValidator.ValidationResult vr = responseValidator.validate(answer, sourceIds);
                    if (!vr.valid()) {
                        limitations.addAll(vr.issues());
                        if (vr.issues().stream().anyMatch(i -> i.contains("Prompt leakage"))) {
                            answer = "The system detected an invalid response pattern. Please refer to the official warning or emergency authority.";
                            groundingStatus = "SAFETY_VIOLATION";
                        } else {
                            groundingStatus = "ANSWERED";
                        }
                    } else {
                        groundingStatus = "ANSWERED";
                    }
                }
            }
        }

        // 10. Record ASSISTANT message in database
        int assistantSeq = session.getMessageCount() + 1;
        UUID assistantMessageId = UUID.randomUUID();
        Instant now = Instant.now();
        ConversationMessage assistantMsg = new ConversationMessage(
                assistantMessageId,
                conversationId,
                MessageRole.ASSISTANT,
                answer,
                activeLanguage.code(),
                pq.intent().name(),
                groundingStatus,
                assistantSeq,
                now,
                null
        );
        messageRepository.save(assistantMsg);
        session.incrementMessageCount();
        sessionRepository.save(session);

        // 11. Format provenance sources
        List<SourceResponse> sources = new ArrayList<>();
        for (KnowledgeRetrievalResult r : retrieved) {
            sources.add(new SourceResponse(
                    r.chunkId().toString(),
                    r.documentTitle(),
                    r.versionId() == null ? null : r.versionId().toString(),
                    r.pageNumber(),
                    r.sectionHeading(),
                    "knowledge_base",
                    "APPROVED"
            ));
        }

        // If sources is empty but offlineMatch exists, populate from card's official source refs
        if (sources.isEmpty() && offlineMatch != null && offlineMatch.card() != null && offlineMatch.card().sourceRefs() != null) {
            for (AnswerCard.SourceRef ref : offlineMatch.card().sourceRefs()) {
                sources.add(new SourceResponse(
                        ref.sourceId(),
                        ref.title() + " (" + ref.authority() + ")",
                        "2026.11-rc1",
                        ref.page(),
                        ref.section(),
                        "offline_knowledge_base",
                        "APPROVED"
                ));
            }
        }

        AlertContextResponse alertResp = null;
        if (alertContext != null) {
            alertResp = new AlertContextResponse(
                    alertContext.alertId(),
                    alertContext.status(),
                    alertContext.event(),
                    alertContext.headline(),
                    alertContext.effectiveTime(),
                    alertContext.expiryTime(),
                    alertContext.expired(),
                    alertContext.cancelled()
            );
        }

        log.info("Conversation message processed: conversationId={}, seq={}, intent={}, status={}",
                conversationId, assistantSeq, pq.intent(), groundingStatus);

        return new ConversationMessageResponse(
                conversationId,
                assistantMessageId,
                assistantSeq,
                answer,
                activeLanguage.code(),
                pq.intent().name(),
                groundingStatus,
                alertResp,
                sources,
                limitations,
                session.getStatus(),
                now,
                mode,
                confidence,
                liveDataAvailable,
                disclosure,
                steps,
                escalation,
                knowledgeVersion,
                reviewedAt
        );
    }

    /**
     * Retrieves paginated dialogue history (guarantees system prompts are never exposed).
     */
    @Transactional(readOnly = true)
    public Page<MessageHistoryResponse> getMessages(UUID conversationId, String rawToken, Pageable pageable) {
        sessionManager.getSessionAndVerify(conversationId, rawToken);

        return messageRepository.findByConversationIdAndMessageRoleNotOrderBySequenceNumberAsc(
                conversationId, MessageRole.SYSTEM, pageable
        ).map(m -> new MessageHistoryResponse(
                m.getId(),
                m.getMessageRole(),
                m.getMessageContent(),
                m.getLanguage(),
                m.getIntent(),
                m.getGroundingStatus(),
                m.getSequenceNumber(),
                m.getCreatedAt()
        ));
    }

    /**
     * Retrieves session details.
     */
    @Transactional(readOnly = true)
    public ConversationDetailsResponse getConversation(UUID conversationId, String rawToken) {
        ConversationSession session = sessionManager.getSessionAndVerify(conversationId, rawToken);
        return toDetailsResponse(session);
    }

    /**
     * Closes an active conversation.
     */
    @Transactional
    public ConversationDetailsResponse closeConversation(UUID conversationId, String rawToken) {
        ConversationSession session = sessionManager.closeSession(conversationId, rawToken);
        return toDetailsResponse(session);
    }

    /**
     * Updates preferred language for a conversation.
     */
    @Transactional
    public ConversationDetailsResponse updateLanguage(UUID conversationId, String rawToken, UpdateLanguageRequest request) {
        ConversationSession session = sessionManager.updateLanguage(conversationId, rawToken, request.preferredLanguage());
        return toDetailsResponse(session);
    }

    /**
     * Deletes a conversation session and all its message history.
     */
    @Transactional
    public void deleteConversation(UUID conversationId, String rawToken) {
        sessionManager.deleteSession(conversationId, rawToken);
    }

    private ConversationDetailsResponse toDetailsResponse(ConversationSession session) {
        return new ConversationDetailsResponse(
                session.getId(),
                session.getStatus(),
                session.getPreferredLanguage(),
                session.getLinkedAlertId(),
                session.getMessageCount(),
                session.getCreatedAt(),
                session.getLastActivityAt(),
                session.getExpiresAt(),
                session.getMetadata()
        );
    }
}
