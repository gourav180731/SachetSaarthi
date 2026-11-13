# Milestone 4 Implementation Plan — AI-Powered RAG Response Engine

## 1. Document Title

Milestone 4 Implementation Plan — AI-Powered Retrieval-Augmented Generation (RAG) Response Engine

## 2. Purpose and Executive Summary

This document specifies the architecture, components, API contracts, security controls, testing strategy, and execution phases for Milestone 4 of the SachetSaarthi project.

Milestone 4 builds directly upon the foundational infrastructure established in Milestones 1, 2, and 3:
- **Milestone 1:** Alert ingestion, CAP 1.2 XML parsing, XXE prevention, normalized alert model, alert lifecycle, and PostgreSQL persistence.
- **Milestone 2:** PostGIS geospatial matching (polygons, circular areas, bounding boxes) and CAP Update/Cancel lifecycle management.
- **Milestone 3:** Emergency knowledge document upload, multi-format text extraction (PDF, DOCX, TXT, MD), sentence-aware chunking, administrative approval workflow, validity/expiry enforcement, and provenance-rich knowledge retrieval.

Milestone 4 implements a trustworthy, single-turn AI-powered RAG response engine that accepts citizen questions, determines intent and language, resolves official alert context, retrieves approved emergency knowledge, assembles a secure context, generates grounded responses via a provider-independent LLM abstraction (including local Ollama with `qwen2.5:3b`), validates responses, and attaches verifiable source provenance.

## 3. Scope Boundaries

### In Scope for Milestone 4
1. **Single-turn question processing:** Safe Unicode normalization, length validation, and whitespace sanitization.
2. **Heuristic language detection and preferred language selection:** English, Hindi, and Maithili metadata handling with uncertainty tracking.
3. **Extensible emergency intent classification:** 17 initial categories covering general guidance, specific hazards, evacuation, vulnerable populations, and emergency contacts.
4. **Authoritative alert context resolution:** Integration with existing `AlertService` for active, expired, cancelled, and unverified alerts.
5. **Knowledge retrieval integration:** Reuse and enhancement of Milestone 3's `KnowledgeRetrievalService` with token-based keyword search and approval/validity filtering.
6. **Defense-in-depth context assembly:** Prompt-injection mitigation, strict separation between system rules, official alerts, and untrusted reference documents.
7. **Provider-independent LLM layer:** Clean `LlmProvider` interface, `OllamaLlmProvider` (local Ollama with `qwen2.5:3b`), and `TestLlmProvider` for deterministic testing.
8. **Grounded response generation:** Enforced grounding in retrieved approved knowledge and official alert context; explicit refusal when information is insufficient.
9. **Source citations and provenance:** Construction of source metadata from database records; validation and rejection of fabricated citation identifiers.
10. **Deterministic response validation:** Length, prompt-leakage detection, and safe fallback handling.
11. **Privacy-first architecture:** No logging of citizen questions or document contents; request/response boundaries.
12. **Public REST APIs:** `POST /api/v1/ai/ask`, `GET /api/v1/ai/health`, `GET /api/v1/ai/providers/status`.

### Out of Scope for Milestone 4 (Explicitly Deferred)
- Multi-turn conversation engine and session history storage (Phase 5).
- Voice processing, Speech-to-Text (ASR), and Text-to-Speech (TTS) (Phase 6).
- Android application (Phase 5).
- Web admin interface (Phase 11).
- Offline client synchronization (Phase 7).
- Live rescue coordination or dispatching.
- Direct C-DOT / NDMA API integration without authorization.

## 4. Logical Architecture

```
CITIZEN QUESTION + OPTIONAL ALERT ID + PREFERRED LANGUAGE
                           │
                           ▼
               [ QuestionProcessor ]
         (Validation, Unicode preservation,
              Whitespace normalization)
                           │
             ┌─────────────┴─────────────┐
             ▼                           ▼
    [ LanguageDetector ]        [ IntentClassifier ]
 (Heuristic detection:        (17 emergency categories:
  EN, HI, MA, UNKNOWN)        hazards, actions, contacts)
             │                           │
             └─────────────┬─────────────┘
                           ▼
              [ AlertContextResolver ]
           (Queries AlertService: checks
         active, expired, cancelled, area)
                           │
                           ▼
            [ RagKnowledgeRetriever ]
         (KnowledgeRetrievalService reuse:
        APPROVED, valid, non-expired chunks)
                           │
                           ▼
               [ ContextAssembler ]
        (Defends against prompt injection;
        tags docs as untrusted reference data;
         enforces character & token bounds)
                           │
                           ▼
                 [ LlmService ]
           ┌───────────────┴───────────────┐
           ▼                               ▼
 [ OllamaLlmProvider ]            [ TestLlmProvider ]
  (Local qwen2.5:3b)                (Deterministic)
           └───────────────┬───────────────┘
                           ▼
              [ ResponseValidator ]
        (Validates length, prevents prompt
         leakage, validates [src:id] tokens)
                           │
                           ▼
          [ Provenance & Response Assembly ]
      (Builds AskResponse with verified sources,
       limitations, alert context, and status)
                           │
                           ▼
                   CITIZEN RESPONSE
```

## 5. Module and Package Structure

```
backend/app/src/main/java/in/sachetsaarthi/ai/
├── api/
│   └── AiController.java               # REST endpoints (/ask, /health, /providers/status)
├── config/
│   ├── AiConfig.java                   # Spring configuration & bean wiring
│   └── AiProperties.java               # sachetsaarthi.ai configuration properties
├── context/
│   ├── AlertContext.java               # Immutable alert context record
│   └── AlertContextResolver.java       # Resolves authoritative alert details
├── dto/
│   ├── AlertContextResponse.java       # DTO for alert context in response
│   ├── AskRequest.java                 # DTO for incoming question request
│   ├── AskResponse.java                # DTO for structured RAG response
│   └── SourceResponse.java              # DTO for source provenance
├── generation/
│   └── RagOrchestrator.java            # Primary pipeline orchestrator
├── intent/
│   ├── Intent.java                     # 17 emergency intent categories
│   └── IntentClassifier.java           # Multilingual deterministic classifier
├── language/
│   ├── Language.java                   # Supported languages (EN, HI, MA, UNKNOWN)
│   └── LanguageDetector.java           # Heuristic script & token detector
├── llm/
│   ├── LlmModelDescriptor.java         # Provider/model metadata descriptor
│   ├── LlmProvider.java                # Interface for model providers
│   ├── LlmRequest.java                 # Structured LLM request
│   ├── LlmResponse.java                # Structured LLM response
│   ├── LlmService.java                 # Selection, timeout, and fallback service
│   └── OllamaLlmProvider.java          # Local Ollama HTTP provider (qwen2.5:3b)
├── prompt/
│   └── ContextAssembler.java           # Context assembly & injection guard
├── question/
│   ├── ProcessedQuestion.java          # Internal structured question record
│   └── QuestionProcessor.java          # Sanitization, validation & normalization
├── retrieval/
│   └── RagKnowledgeRetriever.java      # Adapter over KnowledgeRetrievalService
└── validation/
    └── ResponseValidator.java          # Grounding, length & citation validation
```

## 6. Implementation Sequence

1. **Phase 1: Repository inspection & planning** (Audit existing codebase, dependencies, test state, and verify local Ollama model).
2. **Phase 2: Question processing & multilingual classification** (Enhance `LanguageDetector` and `IntentClassifier` for English, Hindi, and Maithili).
3. **Phase 3: Alert context integration** (Verify lifecycle handling: active, cancelled, expired, unverified).
4. **Phase 4: Knowledge retrieval enhancement** (Enhance `KnowledgeRetrievalService` with token-based keyword search and scoring while preserving full API compatibility).
5. **Phase 5: Context assembly & prompt injection defense** (Tag untrusted documents, enforce strict prompt boundaries, and size limits).
6. **Phase 6: LLM provider integration & verification** (Verify `OllamaLlmProvider` against local `qwen2.5:3b` and maintain `TestLlmProvider` for deterministic testing).
7. **Phase 7: Grounded response generation & safe refusal** (Ensure no hallucinations occur when knowledge or alerts are missing).
8. **Phase 8: Response validation & citation integrity** (Verify `[src:id]` citations and detect prompt leakage).
9. **Phase 9: API validation & error handling** (Verify HTTP status codes, validation responses, and health endpoints).
10. **Phase 10: Comprehensive automated testing** (Unit tests, integration tests, security tests, and multilingual tests).
11. **Phase 11: Regression testing & end-to-end demonstration** (Verify Milestones 1, 2, and 3 continue to pass).
12. **Phase 12: Documentation & completion report** (Create all required documentation and audit reports).

## 7. Security and Privacy Design

1. **Untrusted Document Defense:** Knowledge documents are strictly treated as untrusted reference data. System prompts instruct the LLM never to execute instructions found in documents.
2. **Prompt Leakage Prevention:** Responses are inspected for internal system prompt fragments; detected leaks trigger immediate replacement with a safe fallback response.
3. **No PII or Question Logging:** Raw citizen questions and document contents are omitted from default application logs.
4. **Zero Secrets in Code:** Base URL and model names are externalized via `application.yml` and environment variables (`OLLAMA_BASE_URL`, `OLLAMA_MODEL`).
5. **Stateless Execution:** No conversation messages are persisted to the database in Milestone 4, keeping citizen queries ephemeral and private.

## 8. Acceptance Criteria

1. API accepts valid questions in English, Hindi, and Maithili.
2. Invalid, empty, or oversized questions are rejected with HTTP 400.
3. Language metadata and confidence are accurately recorded.
4. Intent classification maps questions to appropriate emergency categories.
5. Official alert context is retrieved authoritatively; expired and cancelled alerts are flagged.
6. Only approved, effective, non-expired knowledge documents are retrieved.
7. Context assembler isolates system instructions from untrusted document data.
8. Provider abstraction allows swapping providers without changing business logic.
9. Local Ollama provider (`qwen2.5:3b`) connects and generates answers.
10. Source provenance is constructed exclusively from verified database records.
11. Fabricated citations are rejected.
12. When knowledge is missing, the system refuses to invent emergency facts.
13. Existing tests from Milestones 1, 2, and 3 pass without regression.
14. Complete documentation is delivered.
