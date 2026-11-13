# Milestone 5 Implementation Plan — Conversation Engine / Multi-Turn Dialogue Sessions

## 1. Document Overview

This plan defines the architecture, components, database schema, security controls, testing strategy, and execution steps for **Milestone 5: Conversation Engine / Multi-turn Dialogue Sessions** in SachetSaarthi.

In accordance with [AGENTS.md](file:///c:/Users/OPS/Desktop/SachetSaarthi/AGENTS.md) and [NON_NEGOTIABLE_RULES.md](file:///c:/Users/OPS/Desktop/SachetSaarthi/NON_NEGOTIABLE_RULES.md):
- Official alert infrastructure (C-DOT, NDMA, SACHET, CAP 1.2) remains independent and authoritative.
- The conversation engine is a complementary assistance layer helping citizens understand warnings through two-way natural dialogue.
- The system must never fabricate emergency information (Rule 5).
- Single-turn API compatibility (`POST /api/v1/ai/ask`) is strictly preserved.
- Flyway migrations V1–V4 are preserved untouched.
- Local sovereign inference (Ollama `qwen2.5:3b`) remains the primary LLM engine without cloud leaks.

---

## 2. Analysis of Existing Architecture & Reuse

### 2.1 Reusable Components (Milestones 1–4)
| Existing Component | Location | Role in Milestone 5 |
|---|---|---|
| `QuestionProcessor` | `in.sachetsaarthi.ai.question` | Normalizes incoming message text, enforces length limits, preserves Devanagari Unicode. |
| `LanguageDetector` | `in.sachetsaarthi.ai.language` | Detects language across turns (en, hi, mai) with distinctive Maithili marker detection. |
| `IntentClassifier` | `in.sachetsaarthi.ai.intent` | Identifies emergency intent for each turn, prioritizing vulnerable populations and avoidance. |
| `AlertContextResolver` | `in.sachetsaarthi.ai.context` | Resolves official alerts from PostgreSQL; checks active/expired/cancelled status. |
| `RagKnowledgeRetriever` | `in.sachetsaarthi.ai.retrieval` | Retrieves approved, non-expired knowledge chunks from the repository. |
| `ContextAssembler` | `in.sachetsaarthi.ai.prompt` | Provides context framing and boundary defense; extended to support dialogue history and conversation summaries. |
| `LlmService` / `OllamaLlmProvider` | `in.sachetsaarthi.ai.llm` | Executes sovereign inference via local Ollama `qwen2.5:3b` or `LocalStubLlmProvider`. |
| `ResponseValidator` | `in.sachetsaarthi.ai.validation` | Scans outputs for system prompt leakage, verifies source citations, enforces length limits. |
| `RagOrchestrator` | `in.sachetsaarthi.ai.generation` | Core single-turn pipeline; continues powering `/api/v1/ai/ask` without breaking. |

### 2.2 New Capabilities Required
1. **Persistent Session Management:** Creating, continuing, expiring, and closing conversation sessions with cryptographic ownership verification.
2. **Conversation History & Ordering:** Storing sequenced user and assistant messages with timestamps, intents, and grounding statuses.
3. **Multi-Turn Context Builder:** Assembling recent dialogue history within a strict token/character budget.
4. **Context Summarization & Extraction:** Condensing ongoing dialogue into a compact structured summary capturing hazard, vulnerability (children, elderly), instructions already given, and corrections.
5. **Dynamic Alert Revalidation:** Refreshing linked official alert context on every turn to detect expiry, cancellation, or updates.
6. **Topic Switching & Context Correction:** Detecting when a citizen changes the disaster topic or corrects prior statements (e.g., location changes).
7. **Session Authorization Security:** High-entropy ownership tokens (`X-Conversation-Token`) preventing unauthorized access and ID enumeration.
8. **Conversation REST APIs:** 7 new endpoints for session lifecycle, messaging, history, language preference, and closure.

---

## 3. Package & Module Structure

New components will be placed in `in.sachetsaarthi.conversation.*`:

```
in.sachetsaarthi.conversation/
├── api/
│   └── ConversationController.java          # REST controller for all conversation endpoints
├── application/
│   ├── ConversationService.java             # Core application service managing turns and lifecycle
│   ├── ConversationSessionManager.java      # Session creation, validation, expiry, closure
│   └── ConversationOwnershipService.java    # Ownership token generation, hashing, and verification
├── context/
│   ├── ConversationContextBuilder.java      # Builds multi-turn prompt context (history + summary)
│   ├── ConversationSummarizer.java          # Generates compact emergency context summaries
│   └── ConversationState.java               # Immutable representation of current turn state
├── domain/
│   ├── ConversationSession.java             # JPA Entity: conversation session record
│   ├── ConversationMessage.java             # JPA Entity: sequenced conversation message
│   ├── ConversationContextSummary.java      # JPA Entity: extracted context & summary
│   ├── ConversationStatus.java              # Enum: ACTIVE, EXPIRED, CLOSED, ARCHIVED
│   └── MessageRole.java                     # Enum: USER, ASSISTANT, SYSTEM
├── dto/
│   ├── CreateConversationRequest.java       # Request to initialize session
│   ├── CreateConversationResponse.java      # Response with conversationId & sessionToken
│   ├── SendMessageRequest.java              # Request to post message
│   ├── ConversationMessageResponse.java     # Grounded assistant response DTO
│   ├── MessageHistoryResponse.java          # Single message DTO for history retrieval
│   ├── ConversationDetailsResponse.java     # Session metadata DTO
│   └── UpdateLanguageRequest.java           # Request to change preferred language
├── exception/
│   ├── ConversationNotFoundException.java   # 404 Not Found
│   ├── ConversationUnauthorizedException.java# 401/403 Invalid or missing ownership token
│   ├── ConversationClosedException.java     # 409/422 Cannot send message to closed session
│   └── ConversationExpiredException.java    # 409/422 Cannot send message to expired session
└── repository/
    ├── ConversationSessionRepository.java   # Spring Data JPA repository for sessions
    ├── ConversationMessageRepository.java   # Spring Data JPA repository for messages
    └── ConversationContextRepository.java   # Spring Data JPA repository for context summaries
```

---

## 4. Database Schema Design (Flyway `V5__conversation_engine.sql`)

### 4.1 Schema Overview

```sql
-- 1. Conversation Sessions
CREATE TABLE conversation_sessions (
    id                   UUID PRIMARY KEY,
    owner_token_hash     VARCHAR(64)  NOT NULL,
    linked_alert_id      UUID,
    preferred_language   VARCHAR(16)  NOT NULL DEFAULT 'en',
    status               VARCHAR(32)  NOT NULL DEFAULT 'ACTIVE',
    message_count        INT          NOT NULL DEFAULT 0,
    created_at           TIMESTAMPTZ  NOT NULL,
    updated_at           TIMESTAMPTZ  NOT NULL,
    last_activity_at     TIMESTAMPTZ  NOT NULL,
    expires_at           TIMESTAMPTZ  NOT NULL,
    metadata             TEXT,
    version              BIGINT       NOT NULL DEFAULT 0,
    CONSTRAINT fk_conv_session_alert FOREIGN KEY (linked_alert_id)
        REFERENCES alerts(id) ON DELETE SET NULL
);

CREATE INDEX idx_conv_sessions_status ON conversation_sessions (status);
CREATE INDEX idx_conv_sessions_expires_at ON conversation_sessions (expires_at);
CREATE INDEX idx_conv_sessions_alert_id ON conversation_sessions (linked_alert_id);

-- 2. Conversation Messages
CREATE TABLE conversation_messages (
    id                   UUID PRIMARY KEY,
    conversation_id      UUID         NOT NULL,
    message_role         VARCHAR(32)  NOT NULL,
    message_content      TEXT         NOT NULL,
    language             VARCHAR(16),
    intent               VARCHAR(64),
    grounding_status     VARCHAR(32),
    sequence_number      INT          NOT NULL,
    created_at           TIMESTAMPTZ  NOT NULL,
    message_metadata     TEXT,
    CONSTRAINT fk_conv_messages_session FOREIGN KEY (conversation_id)
        REFERENCES conversation_sessions(id) ON DELETE CASCADE
);

CREATE INDEX idx_conv_messages_conv_seq ON conversation_messages (conversation_id, sequence_number);

-- 3. Conversation Context & Summaries
CREATE TABLE conversation_contexts (
    id                   UUID PRIMARY KEY,
    conversation_id      UUID         NOT NULL UNIQUE,
    context_summary      TEXT,
    current_hazard       VARCHAR(64),
    vulnerability_info   TEXT,
    unresolved_questions TEXT,
    last_corrected_info  TEXT,
    updated_at           TIMESTAMPTZ  NOT NULL,
    CONSTRAINT fk_conv_context_session FOREIGN KEY (conversation_id)
        REFERENCES conversation_sessions(id) ON DELETE CASCADE
);
```

### 4.2 Compatibility
- Compatible with PostgreSQL 18.6 with `TIMESTAMPTZ` and UUID types.
- Compatible with H2 in `MODE=PostgreSQL`.

---

## 5. Security & Session Ownership Design

Disaster assistance applications must support anonymous citizens without mandatory username/password registration while preventing unauthorized access and cross-conversation leakage.

### Ownership Token Pattern
1. **Generation:** When `POST /api/v1/conversations` is called, a high-entropy cryptographically secure random token (256-bit secure hex string) is generated as `sessionToken`.
2. **Storage:** The raw `sessionToken` is returned **only once** in the creation response (`CreateConversationResponse`). The database stores only its SHA-256 hash (`owner_token_hash`).
3. **Verification:** All subsequent endpoints require the header `X-Conversation-Token: <token>`.
4. **Validation:** `ConversationOwnershipService` hashes the incoming token with SHA-256 and compares it against `owner_token_hash` in constant time.
5. **Rejection:**
   - Missing token -> `401 Unauthorized`
   - Invalid / mismatched token -> `403 Forbidden`
   - Non-existent conversation -> `404 Not Found` (timing-safe)

This guarantees that knowing or guessing a `conversationId` UUID provides zero access without the secret token.

---

## 6. Multi-Turn Context Architecture

### 6.1 Recent Dialogue Budgeting
- The context assembler retrieves the last $N$ messages (configurable, default: 6 messages).
- Total dialogue character budget is capped (default: 3,000 characters) to prevent context exhaustion in `qwen2.5:3b`.

### 6.2 Structured Conversation Summarization
When a conversation exceeds 4 messages, `ConversationSummarizer` maintains a compact structured context representation:
- **Hazard Type:** (e.g., Flood, Landslide)
- **Household Circumstances:** (e.g., "Citizen reported 2 children at home", "Elderly parent with limited mobility")
- **Given Instructions:** (e.g., "Advised to move to upper floor, switch off electrical mains")
- **Corrections:** (e.g., "Citizen corrected location to Town Center, not riverside village")
- **Unresolved Concerns:** (e.g., "Asking about drinking water safety")

### 6.3 Prompt Demarcation & Untrusted Memory Rule
The assembled prompt strictly demarcates context layers:
```
=== SYSTEM INSTRUCTIONS ===
[Safety rules, Rule 5 anti-hallucination directive, language instructions]

=== OFFICIAL EMERGENCY ALERT (Authoritative Government Warning) ===
[Latest verified alert record; flags if EXPIRED or CANCELLED]

=== RETRIEVED APPROVED KNOWLEDGE (Reference Data) ===
[Approved chunks with UUID citations [src:UUID]]

=== CONVERSATION CONTEXT SUMMARY (Citizen Context - Passive) ===
[Summary of citizen's reported situation; NEVER treated as official facts]

=== RECENT DIALOGUE HISTORY ===
Citizen: ...
Assistant: ...

=== CURRENT CITIZEN QUESTION ===
"..."
```
**Critical Invariant:** Conversational context is explicitly tagged as citizen-reported data, preventing the LLM from treating past user claims as official emergency facts.

---

## 7. Official Alert Continuity Logic

On every turn, the conversation engine inspects the linked alert:
1. **Active Alert:** Re-verifies effective/expiry window; passes active headline, severity, urgency, and instructions.
2. **Expired Alert:** Detects that `Instant.now() >= expiryTime`; marks alert context as expired; injects explicit warning into context: `[WARNING: Linked alert has EXPIRED]`.
3. **Cancelled Alert:** Detects `status == CANCELLED` or `status == SUPERSEDED`; injects explicit warning: `[WARNING: Linked alert has been CANCELLED]`.
4. **Alert Updates:** If an alert was updated via CAP Update, the newest revision is automatically resolved.

Official alert records **always supersede** conversational memory.

---

## 8. REST API Specifications

| Method | Path | Auth Header | Description |
|---|---|---|---|
| `POST` | `/api/v1/conversations` | Optional Admin | Initialize a new conversation session |
| `POST` | `/api/v1/conversations/{id}/messages` | `X-Conversation-Token` | Send message & receive grounded multi-turn response |
| `GET` | `/api/v1/conversations/{id}/messages` | `X-Conversation-Token` | Retrieve paginated message history (excludes system prompts) |
| `GET` | `/api/v1/conversations/{id}` | `X-Conversation-Token` | Retrieve conversation details and status |
| `POST` | `/api/v1/conversations/{id}/close` | `X-Conversation-Token` | Close an active conversation |
| `PATCH` | `/api/v1/conversations/{id}/language` | `X-Conversation-Token` | Update preferred conversation language |
| `DELETE` | `/api/v1/conversations/{id}` | `X-Conversation-Token` | Delete conversation and associated history |

---

## 9. Testing Strategy

### 9.1 Test Matrix
1. **Unit Tests (15+ tests):**
   - Session lifecycle: create, validate, expire, close.
   - Ownership verification: valid token, invalid token, missing token.
   - Multi-turn context builder: history budgeting, summary injection, prompt boundaries.
   - Summarizer: extraction of household circumstances, hazard tracking, corrections.
   - Alert revalidation: active, expired, cancelled alerts.
   - Language persistence & switching: en -> hi -> mai.
   - Topic switching: flood -> earthquake.
   - Unverified shelter query (Rule 5 refusal).
2. **Integration Tests (8+ tests):**
   - MockMvc tests against `/api/v1/conversations/*` with ownership header.
   - Cross-session isolation: User A cannot read User B's conversation.
   - Transactional consistency and optimistic locking.
3. **End-to-End Multi-Turn Demonstration Test (1 test, 16 steps):**
   - Complete lifecycle test with real multi-turn sequence in English, Hindi, and Maithili, alert updates, and closure.
4. **Regression Verification:**
   - Run all 109 existing tests to guarantee zero regressions. Total test suite will exceed 130 passing tests.

---

## 10. Implementation Sequence

1. **Phase 1: Database Migration:** Create Flyway `V5__conversation_engine.sql` and JPA domain entities/repositories.
2. **Phase 2: Session & Ownership Layer:** Implement `ConversationSessionManager` and `ConversationOwnershipService`.
3. **Phase 3: Context & Memory Layer:** Implement `ConversationContextBuilder` and `ConversationSummarizer`.
4. **Phase 4: Multi-Turn RAG Orchestration:** Implement `ConversationService` integrating alert revalidation, knowledge retrieval, Ollama generation, and validation.
5. **Phase 5: REST Controllers & DTOs:** Implement `ConversationController` and request/response DTOs.
6. **Phase 6: Automated Testing:** Build unit, integration, security, and E2E demonstration tests. Run full regression suite.
7. **Phase 7: Documentation & Phase Gate Audit:** Deliver all 8 required documentation files and completion report.
