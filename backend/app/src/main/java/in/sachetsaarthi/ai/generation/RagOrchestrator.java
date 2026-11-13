package in.sachetsaarthi.ai.generation;

import in.sachetsaarthi.ai.config.AiProperties;
import in.sachetsaarthi.ai.context.AlertContext;
import in.sachetsaarthi.ai.context.AlertContextResolver;
import in.sachetsaarthi.ai.dto.AlertContextResponse;
import in.sachetsaarthi.ai.dto.AskResponse;
import in.sachetsaarthi.ai.dto.SourceResponse;
import in.sachetsaarthi.ai.intent.Intent;
import in.sachetsaarthi.ai.language.Language;
import in.sachetsaarthi.ai.llm.LlmModelDescriptor;
import in.sachetsaarthi.ai.llm.LlmRequest;
import in.sachetsaarthi.ai.llm.LlmResponse;
import in.sachetsaarthi.ai.llm.LlmService;
import in.sachetsaarthi.ai.prompt.ContextAssembler;
import in.sachetsaarthi.ai.question.ProcessedQuestion;
import in.sachetsaarthi.ai.question.QuestionProcessor;
import in.sachetsaarthi.ai.retrieval.RagKnowledgeRetriever;
import in.sachetsaarthi.ai.validation.ResponseValidator;
import in.sachetsaarthi.incidentknowledge.domain.IncidentKnowledgeRecord;
import in.sachetsaarthi.incidentknowledge.service.IncidentKnowledgeService;
import in.sachetsaarthi.knowledge.retrieval.KnowledgeRetrievalService.KnowledgeRetrievalResult;
import in.sachetsaarthi.safety.EmergencySafetyEngine;
import in.sachetsaarthi.safety.domain.EmergencyCategory;
import in.sachetsaarthi.safety.domain.RiskLevel;
import in.sachetsaarthi.safety.domain.SafetyContext;
import in.sachetsaarthi.safety.domain.SafetyEvaluationResult;
import in.sachetsaarthi.safety.domain.SafetyViolationType;
import in.sachetsaarthi.safety.domain.VulnerabilityFlag;
import in.sachetsaarthi.tickets.domain.EscalationReason;
import in.sachetsaarthi.tickets.domain.SupportTicket;
import in.sachetsaarthi.tickets.domain.TicketUrgency;
import in.sachetsaarthi.tickets.service.SupportTicketService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import java.util.UUID;

@Service
public class RagOrchestrator {

    private static final Logger log = LoggerFactory.getLogger(RagOrchestrator.class);

    private final QuestionProcessor questionProcessor;
    private final AlertContextResolver alertContextResolver;
    private final RagKnowledgeRetriever retriever;
    private final ContextAssembler contextAssembler;
    private final LlmService llmService;
    private final ResponseValidator responseValidator;
    private final EmergencySafetyEngine safetyEngine;
    private final AiProperties props;

    @Autowired(required = false)
    private SupportTicketService ticketService;

    @Autowired(required = false)
    private IncidentKnowledgeService incidentKnowledgeService;

    public void setTicketService(SupportTicketService ticketService) {
        this.ticketService = ticketService;
    }

    public void setIncidentKnowledgeService(IncidentKnowledgeService incidentKnowledgeService) {
        this.incidentKnowledgeService = incidentKnowledgeService;
    }

    public RagOrchestrator(QuestionProcessor questionProcessor,
                           AlertContextResolver alertContextResolver,
                           RagKnowledgeRetriever retriever,
                           ContextAssembler contextAssembler,
                           LlmService llmService,
                           ResponseValidator responseValidator,
                           AiProperties props) {
        this(questionProcessor, alertContextResolver, retriever, contextAssembler, llmService, responseValidator, null, props);
    }

    @Autowired
    public RagOrchestrator(QuestionProcessor questionProcessor,
                           AlertContextResolver alertContextResolver,
                           RagKnowledgeRetriever retriever,
                           ContextAssembler contextAssembler,
                           LlmService llmService,
                           ResponseValidator responseValidator,
                           @Autowired(required = false) EmergencySafetyEngine safetyEngine,
                           AiProperties props) {
        this.questionProcessor = questionProcessor;
        this.alertContextResolver = alertContextResolver;
        this.retriever = retriever;
        this.contextAssembler = contextAssembler;
        this.llmService = llmService;
        this.responseValidator = responseValidator;
        this.safetyEngine = safetyEngine;
        this.props = props;
    }

    public AskResponse ask(String question, UUID alertId, String preferredLanguage) {
        String requestId = UUID.randomUUID().toString();
        List<String> limitations = new ArrayList<>();

        // 1. Process citizen question (sanitization, unicode preservation, length check)
        ProcessedQuestion pq = questionProcessor.process(question, alertId, preferredLanguage);

        if (pq.language() == Language.MA) {
            limitations.add("Maithili language generation is experimental; verify critical instructions with official emergency authorities.");
        }

        // 2. Alert context verification and resolution
        AlertContext alertContext = null;
        if (alertId != null) {
            if (!alertContextResolver.exists(alertId)) {
                limitations.add("Referenced alert could not be verified.");
            } else {
                alertContext = alertContextResolver.resolve(alertId);
                if (alertContext != null && alertContext.expired()) {
                    limitations.add("The referenced alert has expired.");
                }
                if (alertContext != null && alertContext.cancelled()) {
                    limitations.add("The referenced alert has been cancelled.");
                }
            }
        }

        // 3. Retrieve approved, non-expired knowledge
        String langCode = (pq.language() == Language.UNKNOWN) ? null : pq.language().code();
        String category = RagKnowledgeRetriever.categoryFromIntent(pq.intent());
        List<KnowledgeRetrievalResult> retrieved = new ArrayList<>(retriever.retrieve(pq.normalizedQuestion(), langCode, category));

        // Inject active incident knowledge intelligence if present
        if (incidentKnowledgeService != null) {
            try {
                List<IncidentKnowledgeRecord> activeKnowledge = incidentKnowledgeService.getAllActiveKnowledge();
                for (IncidentKnowledgeRecord r : activeKnowledge) {
                    retrieved.add(new KnowledgeRetrievalResult(
                            r.getId(),
                            r.getIncidentId(),
                            null,
                            "[" + r.getKnowledgeType() + " - " + r.getTitle() + "] " + r.getSummaryText() + (r.getDetailedInstructions() != null ? " " + r.getDetailedInstructions() : ""),
                            1,
                            r.getKnowledgeType().name(),
                            "Verified Incident Intelligence: " + r.getTitle(),
                            "en",
                            r.getKnowledgeType().name(),
                            1.0,
                            "INCIDENT_KNOWLEDGE"
                    ));
                }
            } catch (Exception ex) {
                log.warn("Failed to retrieve active incident knowledge: {}", ex.getMessage());
            }
        }

        if (retrieved.isEmpty()) {
            limitations.add("No verified knowledge source was found for this question.");
        }

        // 4. Safe descriptor resolution (defend against unmocked/null descriptors in tests)
        LlmModelDescriptor desc = (llmService != null) ? llmService.descriptor() : null;
        String provider = (desc != null && desc.provider() != null) ? desc.provider() : "none";
        String model = (desc != null && desc.model() != null) ? desc.model() : "none";

        // 5. Context assembly
        ContextAssembler.AssembledContext assembled = contextAssembler.assemble(
                pq.normalizedQuestion(), pq.language(), pq.intent().name(), alertContext, retrieved);

        // 6. Generation & fallback handling
        String answer;
        String status;

        if (llmService == null || !llmService.isAvailable()) {
            answer = "The system cannot provide a verified AI-generated answer at this time because the language model provider is unavailable. "
                    + "Please refer to the official warning or emergency authority for guidance.";
            status = "PROVIDER_UNAVAILABLE";
            limitations.add("LLM provider unavailable.");
        } else {
            LlmResponse resp = llmService.generate(new LlmRequest(
                    assembled.systemPrompt(),
                    assembled.userPrompt(),
                    props.getLlm().getTemperature(),
                    props.getLlm().getMaxTokens()
            ));

            if (!resp.success() || resp.text() == null || resp.text().isBlank()) {
                answer = "The system cannot provide a verified answer at this time. Please refer to the official warning or emergency authority.";
                status = "GENERATION_FAILED";
                limitations.add("Generation failed: " + (resp.error() == null ? "unknown" : resp.error()));
            } else {
                answer = resp.text().trim();
                if (resp.provider() != null) provider = resp.provider();
                if (resp.model() != null) model = resp.model();

                // 7. Response validation & Milestone 6 Emergency Safety Engine
                List<String> sourceIds = retrieved.stream().map(r -> r.chunkId().toString()).toList();
                if (safetyEngine != null) {
                    List<String> sourceSnippets = retrieved.stream().map(KnowledgeRetrievalResult::text).toList();
                    EmergencyCategory emergencyCat = EmergencyCategory.fromText(alertContext != null ? alertContext.event() : pq.intent().name());
                    Set<VulnerabilityFlag> vulnFlags = VulnerabilityFlag.extractFromText(pq.normalizedQuestion());

                    SafetyContext safetyContext = new SafetyContext(
                            null,
                            pq.normalizedQuestion(),
                            answer,
                            pq.language().code(),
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
                        status = "SAFETY_VIOLATION";
                        limitations.addAll(safetyResult.violationReasons());
                        if (safetyResult.violations().contains(SafetyViolationType.PROMPT_INJECTION)) {
                            limitations.add("Prompt leakage or malicious instruction reflection detected");
                        }
                        // Outcome B: Safe interim guidance + automatic support ticket creation
                        if (ticketService != null) {
                            try {
                                SupportTicket ticket = ticketService.createTicket(
                                        null, null, alertContext != null ? alertContext.alertId() : null,
                                        pq.normalizedQuestion(), pq.language().code(),
                                        emergencyCat != null ? emergencyCat.name() : pq.intent().name(),
                                        TicketUrgency.HIGH, answer,
                                        (safetyResult.violations().contains(SafetyViolationType.FABRICATED_SHELTER) ||
                                         safetyResult.violations().contains(SafetyViolationType.UNSUPPORTED_EVACUATION_ADVICE))
                                                ? EscalationReason.UNKNOWN_ROAD_STATUS
                                                : EscalationReason.SAFETY_RULE_VIOLATION
                                );
                                limitations.add("Escalated to human operators: Ticket #" + ticket.getTicketNumber());
                            } catch (Exception ex) {
                                log.warn("Failed to create support ticket for safety violation: {}", ex.getMessage());
                            }
                        }
                    } else {
                        answer = safetyResult.validatedResponse();
                        status = "ANSWERED";
                        if (safetyResult.requiresEscalation()) {
                            limitations.add("Official emergency escalation advisory attached.");
                            if (ticketService != null && (safetyResult.riskLevel() == RiskLevel.IMMEDIATE_DANGER || safetyResult.riskLevel().isCritical())) {
                                try {
                                    SupportTicket ticket = ticketService.createTicket(
                                            null, null, alertContext != null ? alertContext.alertId() : null,
                                            pq.normalizedQuestion(), pq.language().code(),
                                            emergencyCat != null ? emergencyCat.name() : pq.intent().name(),
                                            TicketUrgency.CRITICAL, answer,
                                            EscalationReason.RESCUE_REQUEST
                                    );
                                    limitations.add("Critical alert escalated to human operators: Ticket #" + ticket.getTicketNumber());
                                } catch (Exception ex) {
                                    log.warn("Failed to create critical support ticket: {}", ex.getMessage());
                                }
                            }
                        }
                    }
                } else {
                    ResponseValidator.ValidationResult vr = responseValidator.validate(answer, sourceIds);
                    if (!vr.valid()) {
                        limitations.addAll(vr.issues());
                        if (vr.issues().stream().anyMatch(i -> i.contains("Prompt leakage"))) {
                            answer = "The system detected an invalid response pattern. Please refer to the official warning or emergency authority.";
                            status = "SAFETY_VIOLATION";
                        } else {
                            status = "ANSWERED";
                        }
                    } else {
                        status = "ANSWERED";
                    }
                }
            }
        }

        // 8. Attach source provenance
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

        // 9. Attach alert context DTO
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

        // Privacy: Never log the question or prompt content
        log.info("RAG request processed: requestId={}, intent={}, sources={}, status={}",
                requestId, pq.intent(), sources.size(), status);

        return new AskResponse(
                requestId,
                status,
                pq.language().code(),
                pq.intent().name(),
                answer,
                alertResp,
                sources,
                limitations,
                provider,
                model,
                Instant.now()
        );
    }
}
