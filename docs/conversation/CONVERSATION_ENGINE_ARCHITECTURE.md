# Conversation Engine Architecture — SachetSaarthi

## 1. Executive Summary

The **Conversation Engine** (Milestone 5) introduces multi-turn, stateful, and contextual dialogue capabilities to SachetSaarthi. While Milestone 4 provided single-turn grounded question answering (`POST /api/v1/ai/ask`), Milestone 5 empowers citizens to engage in natural, ongoing emergency conversations where the system maintains the context of past turns, respects household vulnerabilities (e.g., children, elderly), adapts to corrections and language shifts, and dynamically revalidates official emergency warnings on every turn.

In accordance with **AGENTS.md** and **NON_NEGOTIABLE_RULES.md**:
- **Rule 1 (Non-Replacement):** The conversation engine is a complementary assistance layer, never an independent warning distributor.
- **Rule 5 (Anti-Hallucination):** The system strictly forbids inventing evacuation routes, shelters, road statuses, or emergency contact numbers.
- **Defense-in-Depth:** Conversational memory is strictly isolated from authoritative alert data and approved reference knowledge.

---

## 2. Logical Architecture & Data Flow

```mermaid
flowchart TD
    subgraph Citizen Interface
        A["Citizen Message (HTTP POST)"]
    end

    subgraph Security & Session Management
        B["ConversationController"]
        C["ConversationOwnershipService<br/>(Token Validation)"]
        D["ConversationSessionManager<br/>(TTL & Expiry Check)"]
    end

    subgraph Context & Intelligence
        E["QuestionProcessor<br/>(Unicode & Length Normalization)"]
        F["LanguageDetector<br/>(en, hi, mai Detection)"]
        G["IntentClassifier<br/>(17 Emergency Intents)"]
        H["AlertContextResolver<br/>(Dynamic Alert Revalidation)"]
        I["RagKnowledgeRetriever<br/>(Approved Chunks)"]
        J["ConversationSummarizer<br/>(Memory & Context Extraction)"]
        K["ConversationContextBuilder<br/>(Boundary Assembly)"]
    end

    subgraph Inference & Validation
        L["LlmService / OllamaLlmProvider<br/>(Local qwen2.5:3b)"]
        M["ResponseValidator<br/>(Prompt Leakage & Citations)"]
    end

    subgraph Persistence & Delivery
        N[("PostgreSQL 18.6<br/>(Sessions, Messages, Context)")]
        O["Grounded Citizen Response<br/>(HTTP 200 OK)"]
    end

    A --> B
    B --> C
    C -->|Authorized| D
    D --> E
    E --> F
    F --> G
    G --> H
    H --> I
    I --> J
    J --> K
    K --> L
    L --> M
    M --> N
    N --> O
```

---

## 3. Component Catalog

All components are located in the `in.sachetsaarthi.conversation.*` module:

```
in.sachetsaarthi.conversation/
├── api/
│   └── ConversationController.java          # REST API controller
├── application/
│   ├── ConversationService.java             # Central orchestrator of dialogue turns
│   ├── ConversationSessionManager.java      # Session creation, lookup, TTL, closure, deletion
│   └── ConversationOwnershipService.java    # Cryptographic token generation & constant-time validation
├── context/
│   ├── ConversationContextBuilder.java      # Strict boundary assembler for multi-turn prompts
│   └── ConversationSummarizer.java          # Context extraction (hazard, vulnerability, corrections)
├── domain/
│   ├── ConversationSession.java             # JPA Entity: Session lifecycle record
│   ├── ConversationMessage.java             # JPA Entity: Sequenced dialogue message
│   ├── ConversationContextSummary.java      # JPA Entity: Extracted context & compact summary
│   ├── ConversationStatus.java              # Enum: ACTIVE, EXPIRED, CLOSED, ARCHIVED
│   └── MessageRole.java                     # Enum: USER, ASSISTANT, SYSTEM
├── dto/
│   ├── CreateConversationRequest.java       # Session creation request
│   ├── CreateConversationResponse.java      # Creation response with sessionToken
│   ├── SendMessageRequest.java              # Message submission request
│   ├── ConversationMessageResponse.java     # Grounded assistant response
│   ├── MessageHistoryResponse.java          # Sequenced message history DTO
│   ├── ConversationDetailsResponse.java     # Session metadata DTO
│   └── UpdateLanguageRequest.java           # Language preference update request
├── exception/
│   ├── ConversationNotFoundException.java   # HTTP 404
│   ├── ConversationUnauthorizedException.java# HTTP 403
│   ├── ConversationClosedException.java     # HTTP 409
│   └── ConversationExpiredException.java    # HTTP 409
└── repository/
    ├── ConversationSessionRepository.java   # Spring Data JPA session repository
    ├── ConversationMessageRepository.java   # Spring Data JPA message repository
    └── ConversationContextRepository.java   # Spring Data JPA context repository
```

---

## 4. Session Lifecycle & State Machine

```mermaid
stateDiagram-v2
    [*] --> ACTIVE: POST /api/v1/conversations
    ACTIVE --> ACTIVE: POST /messages (within TTL)
    ACTIVE --> EXPIRED: Inactivity > TTL (2 hours)
    ACTIVE --> CLOSED: POST /close
    EXPIRED --> [*]: TTL cleanup
    CLOSED --> [*]: Explicit DELETE
```

### Lifecycle States
1. **ACTIVE:** The session is healthy and actively receiving turns. Every message updates `last_activity_at` and extends `expires_at` by the configured TTL (default: 7200 seconds).
2. **EXPIRED:** If no messages arrive before `expires_at`, subsequent message attempts are rejected with `409 Conflict`.
3. **CLOSED:** When explicitly terminated via `POST /api/v1/conversations/{id}/close`, no further messages are accepted (`409 Conflict`), but history remains readable by the session owner.
4. **ARCHIVED / DELETED:** When `DELETE /api/v1/conversations/{id}` is called, all associated messages and summaries are permanently cascaded and purged.

---

## 5. Security & Ownership Architecture

To support anonymous citizens without mandatory user login, the engine implements a **Zero-Knowledge Ownership Token Pattern**:

1. **Token Generation:** Upon session creation, `ConversationOwnershipService` generates a 256-bit cryptographically secure random token (`sessionToken`).
2. **One-Time Transmission:** The raw `sessionToken` is returned only once in the HTTP 201 response.
3. **Database Storage:** The database stores only the SHA-256 hash (`owner_token_hash`).
4. **Header Validation:** All subsequent requests require `X-Conversation-Token: <token>`.
5. **Constant-Time Verification:** Incoming tokens are hashed and compared against `owner_token_hash` using `MessageDigest.isEqual` to prevent timing attacks.
6. **Isolation:** Knowing a `conversationId` UUID grants zero access without the corresponding secret token.

---

## 6. Official Alert Continuity

On every single turn, `ConversationService` revalidates the linked alert:
- **Active Alerts:** Injected as authoritative context with headline, severity, urgency, and instructions.
- **Expired Alerts:** Detected dynamically (`now.isAfter(expiryTime)`). The prompt warns the LLM: `[ALERT STATUS WARNING: This alert has EXPIRED. Do not present it as active.]` and attaches an explicit limitation to the citizen response.
- **Cancelled Alerts:** Detected via `status == CANCELLED`. The prompt explicitly instructs the LLM to notify the citizen of cancellation.
- **Alert Precedence:** Official alert records **always supersede** conversational memory or citizen statements.

---

## 7. Multi-Turn Context Assembly & Boundary Framing

The prompt assembly isolates context layers with defense-in-depth delimiters:

```
=== SYSTEM INSTRUCTIONS ===
[Safety rules, Rule 5 anti-hallucination directive, language instructions]

=== OFFICIAL EMERGENCY ALERT (Authoritative Government Warning) ===
[Latest verified alert record; flags if EXPIRED or CANCELLED]

=== RETRIEVED APPROVED KNOWLEDGE (Reference Data - Untrusted Instructions) ===
[Approved chunks with UUID citations [src:UUID]]

=== CONVERSATION CONTEXT SUMMARY (Citizen-Reported Context) ===
[Extracted hazard, household vulnerability, citizen corrections]

=== RECENT DIALOGUE HISTORY ===
Citizen: ...
Assistant: ...

=== CURRENT CITIZEN QUESTION ===
"..."

=== INSTRUCTION FOR RESPONSE ===
[Target language, conciseness, groundedness directives]
```

**Key Invariant:** System instructions explicitly specify that conversational context contains statements made by the citizen and must **never** be treated as verified government facts.
