# System Architecture — SachetSaarthi (Canonical)

## 1. Document Title

System Architecture — SachetSaarthi

## 2. Purpose

This is the canonical system architecture document for SachetSaarthi. It defines the architectural layers, their responsibilities, dependencies, interactions, and boundaries. All other architecture-related documents must reference this document rather than redefine it.

**Single source of truth:** This root-level SYSTEM_ARCHITECTURE.md is the canonical architecture document. The file at `docs/architecture/SYSTEM_ARCHITECTURE.md` is a reference pointer to this document and must not diverge from it.

## 3. Scope

This document covers:
- The seven architectural layers (Layer 1 through Layer 5, plus Cross-Layer Foundation).
- Layer responsibilities and boundaries.
- Dependencies between layers.
- Component interactions and data flow.
- Architecture diagrams (Mermaid).
- Architecture constraints derived from the non-negotiable rules.

## 4. Definitions

| Term | Definition |
|------|------------|
| Official Warning Infrastructure | C-DOT, NDMA, SACHET, CAP-based, Cell Broadcast, or other authorized government alert sources. |
| Normalized Alert | The internal, source-agnostic representation of an alert produced by the Alert Integration Layer. |
| Manual Alert Adapter | Development-only adapter for manually entered test alerts. |
| Emergency Intelligence Engine | Layer 3 submodules for intent, context, RAG, knowledge, GIS, safety, response, and escalation. |
| SachetSaarthi Backend | Java/Spring Boot application implementing Layers 2, 3, and cross-cutting concerns. |
| Citizen App | Android application implementing Layer 5 (citizen conversational assistance). |

## 5. Architectural Layers

### Layer 1: Existing Official Warning Infrastructure

**Authorized future sources:**
- C-DOT.
- NDMA.
- SACHET.
- CAP-based alert sources.
- Cell Broadcast.
- Other authorized government warning sources.

**Current development limitation:**
We do not have authorized access to these systems. A manual alert input mechanism is used during development.

**Boundary:** SachetSaarthi never replaces or sits in the critical path of official alert delivery. Official alerts are distributed independently of SachetSaarthi.

### Layer 2: Alert Integration Layer

**Responsibilities:**
- Manual alert ingestion.
- CAP XML ingestion.
- CAP validation.
- Secure XML parsing (XXE prevention).
- Alert normalization to internal representation.
- Alert lifecycle management (activate, update, cancel, expire).
- Alert activation.
- Source verification.
- Duplicate/replay protection.
- Alert history.
- Original alert payload preservation.

**Adapters:**
- ManualAlertAdapter (development).
- CapXmlAdapter (CAP 1.2 XML).
- OfficialCdotAdapter (FUTURE INTEGRATION — not implemented).
- AuthorizedApiAdapter (FUTURE INTEGRATION — not implemented).

**Output:** Normalized alert representation consumed by Layer 3.

### Layer 3: SachetSaarthi Emergency Intelligence Engine

**Submodules:**
1. Intent Recognition.
2. Conversation Context Management.
3. Verified Retrieval-Augmented Generation (RAG).
4. Emergency Knowledge Repository.
5. Geographic Information System (GIS) integration.
6. Safety Validation Engine.
7. Response Generation.
8. Escalation Decision Engine.

**Responsibility:** Understanding the emergency and preparing grounded, safe assistance.

**Boundary:** Never invents emergency information. All guidance traceable to verified knowledge sources.

### Layer 4A: Voice Engine

**Responsibilities:**
- Automatic Speech Recognition (ASR).
- Language Detection.
- Speech-to-Text.
- Text-to-Speech (TTS).
- Regional-language processing.
- Audio playback.
- Voice interaction management.

**Language priorities:** 1. Hindi, 2. English, 3. Maithili.

**Note:** Maithili ASR/TTS support must be verified through real model availability and native-speaker testing. Do not assume production-grade Maithili support.

### Layer 4B: Accessibility Engine

**Support:**
- Text instructions.
- Audio guidance.
- Voice interaction.
- Visual warning indicators.
- Vibration patterns.
- Adjustable text.
- Simple language.
- Repeat instructions.
- Accessibility preferences.

### Layer 5: Citizen Conversational Assistance

**Citizen interface supports:**
- Viewing active alerts.
- Understanding official instructions.
- Asking questions.
- Speaking naturally.
- Text-based conversation.
- Follow-up questions.
- Regional-language assistance.
- Offline guidance.
- Emergency escalation information.

## 6. Cross-Layer Foundation

These responsibilities apply across all layers:
- Security.
- Privacy.
- Audit logging.
- Monitoring.
- Error handling.
- Resilience.
- Offline fallback.
- Data validation.
- Access control.
- Versioning.
- Testing.

## 7. Architecture Diagram

```mermaid
graph TD
    %% Layer 1: Official Warning Infrastructure
    subgraph L1 [Layer 1: Existing Official Warning Infrastructure]
        C_DOT[C-DOT]
        NDMA[NDMA]
        SACHET[SACHET]
        CAP_SRC[CAP-based Sources]
        CELL[Cell Broadcast]
    end

    %% Layer 2: Alert Integration Layer
    subgraph L2 [Layer 2: Alert Integration Layer]
        MA[ManualAlertAdapter - Dev]
        CA[CapXmlAdapter - CAP 1.2]
        CDA[OfficialCdotAdapter - FUTURE]
        AAA[AuthorizedApiAdapter - FUTURE]
        NORM[Alert Normalization]
        LIFEC[Alert Lifecycle Mgmt]
        HIST[Alert History]
    end

    %% Layer 3: Emergency Intelligence Engine
    subgraph L3 [Layer 3: Emergency Intelligence Engine]
        INT[Intent Recognition]
        CTX[Conversation Context]
        RAG[Verified RAG]
        KNOW[Emergency Knowledge Repository]
        GIS[GIS Integration]
        SAFE[Safety Validation Engine]
        GEN[Response Generation]
        ESC[Escalation Decision Engine]
    end

    %% Layer 4A: Voice Engine
    subgraph L4A [Layer 4A: Voice Engine]
        ASR[ASR / Speech-to-Text]
        TTS[Text-to-Speech]
        LANGID[Language Detection]
        VIM[Voice Interaction Mgmt]
    end

    %% Layer 4B: Accessibility Engine
    subgraph L4B [Layer 4B: Accessibility Engine]
        ACC_TEXT[Text Instructions]
        ACC_AUDIO[Audio Guidance]
        ACC_VISUAL[Visual Indicators]
        ACC_VIB[Vibration Patterns]
        ACC_PREF[Accessibility Preferences]
    end

    %% Layer 5: Citizen Conversational Assistance
    subgraph L5 [Layer 5: Citizen Conversational Assistance]
        APP[Android Citizen App]
    end

    %% Cross-layer
    subgraph XL [Cross-Layer Foundation]
        SEC[Security]
        PRIV[Privacy]
        AUDIT[Audit Logging]
        MON[Monitoring]
        OFF[Offline Fallback]
    end

    %% Data flow
    L1 --> L2
    L2 --> NORM
    NORM --> L3
    L3 --> L4A
    L3 --> L4B
    L4A --> APP
    L4B --> APP
    L5 --> APP
    APP --> L3

    %% Cross-layer connections
    XL -.-> L1
    XL -.-> L2
    XL -.-> L3
    XL -.-> L4A
    XL -.-> L4B
    XL -.-> L5

    %% Styling
    style L1 fill:#f9f,stroke:#333,stroke-width:2px
    style L2 fill:#bbf,stroke:#333,stroke-width:2px
    style L3 fill:#bfb,stroke:#333,stroke-width:2px
    style L4A fill:#ffb,stroke:#333,stroke-width:2px
    style L4B fill:#fbf,stroke:#333,stroke-width:2px
    style L5 fill:#fdd,stroke:#333,stroke-width:2px
    style XL fill:#eee,stroke:#666,stroke-width:2px,stroke-dasharray: 5 5
```

## 8. Component Interaction Diagram

```mermaid
sequenceDiagram
    participant Citizen as Citizen (Android App)
    participant Voice as Voice Engine (4A)
    participant Intel as Emergency Intelligence (Layer 3)
    participant Alerts as Alert Integration (Layer 2)
    participant Manual as ManualAlertAdapter
    participant DB as Database (PostgreSQL)

    Citizen->>Voice: Speak query (Hindi/English/Maithili)
    Voice->>Citizen: TTS response
    Voice->>Intel: Text + language + context
    Intel->>Alerts: Retrieve active alert context
    Alerts->>Manual: Manual alert (dev source)
    Manual->>DB: Store normalized alert
    DB->>Alerts: Alert data
    Alerts->>Intel: Normalized alert
    Intel->>Intel: RAG + Safety Validation
    Intel->>Voice: Grounded safe response
    Voice->>Citizen: Speak response
    Intel->>DB: Audit log
```

## 9. Alert Data Flow Diagram

```mermaid
flowchart TD
    Source[Alert Source: Manual / CAP XML / Future C-DOT]
    Adapter[Alert Integration Adapter]
    Parser[CAP XML Parser - XXE Safe]
    Validator[CAP Validator]
    Normalizer[Alert Normalization]
    Store[Alert Store - Normalized + Original Payload]
    Lifecycle[Alert Lifecycle: Activate/Update/Cancel/Expire]
    History[Alert History]
    Intel[Layer 3: Emergency Intelligence]

    Source --> Adapter
    Adapter --> Parser
    Parser --> Validator
    Validator --> Normalizer
    Normalizer --> Store
    Store --> Lifecycle
    Lifecycle --> History
    Store --> Intel
```

## 10. Dependencies Between Layers

| Layer | Depends On | Provides To |
|-------|------------|-------------|
| Layer 1 | None | Layer 2 (via adapters) |
| Layer 2 | Layer 1 (via adapter interface) | Layer 3 (normalized alerts) |
| Layer 3 | Layer 2 (alerts), Layer 4A (voice context), knowledge repository | Layer 4A, Layer 4B, Layer 5 (responses) |
| Layer 4A | Layer 3 (text to speak) | Layer 5 (speech output) |
| Layer 4B | Layer 3, Layer 5 | Layer 5 (accessibility output) |
| Layer 5 | Layer 3, Layer 4A, Layer 4B | Citizen |

**Key dependency rule:** Layer 3 depends on Layer 2 through the normalized alert interface, not on any specific adapter. This enables adapter replacement (ManualAlertAdapter → OfficialCdotAdapter) without redesign.

## 11. Architecture Constraints (from Non-Negotiable Rules)

| Constraint | Source Rule | Architectural Implication |
|------------|-------------|---------------------------|
| No replacement of official warning infra | Rule 1 | Layer 1 is independent; SachetSaarthi is complementary |
| Official alert delivery independence | Rule 2 | No dependency from Layer 1 to SachetSaarthi backend |
| Manual alerts temporary | Rule 3 | ManualAlertAdapter behind abstraction; not coupled to business logic |
| Adapter-based C-DOT integration | Rule 4 | OfficialCdotAdapter is a pluggable adapter; no redesign |
| Never invent emergency info | Rule 5 | Safety Validation Engine gates all responses |
| Offline mandatory | Rule 6 | Offline fallback in Cross-Layer Foundation; local DB/cache |
| Privacy/security foundational | Rule 7 | Encryption, audit, data minimization across all layers |

## 12. Failure Boundaries

- If Layer 3 (AI backend) fails: Layer 1 official alerts unaffected (Rule 2). Citizen sees cached offline guidance.
- If Layer 2 fails: No new alerts ingested; existing cached alerts remain accessible.
- If Layer 4A (voice) fails: Text fallback available.
- If network is lost: Offline mode with cached alerts and pending message queue.

## 13. Technology Mapping

| Layer | Technology |
|-------|------------|
| Layer 2 | Java, Spring Boot, Spring Data JPA, PostgreSQL, Flyway, CAP 1.2 parser |
| Layer 3 | Java, Spring AI (provider-independent), pgvector, safety rules engine |
| Layer 4A | Android SpeechRecognizer, Android TextToSpeech, BHASHINI (evaluate) |
| Layer 4B | Android accessibility APIs |
| Layer 5 | Android (Java), Room, Retrofit/OkHttp, WorkManager |
| Database | PostgreSQL + PostGIS + pgvector |

## 14. Related Documents

- [AGENTS.md](./AGENTS.md) — Operating constitution.
- [NON_NEGOTIABLE_RULES.md](./NON_NEGOTIABLE_RULES.md) — Rules constraining this architecture.
- [TECH_STACK.md](./TECH_STACK.md) — Technology used per layer.
- [MODULE_RESPONSIBILITIES.md](./docs/architecture/MODULE_RESPONSIBILITIES.md) — Module breakdown.
- [INTEGRATION_ARCHITECTURE.md](./docs/architecture/INTEGRATION_ARCHITECTURE.md) — Adapter details.
- [docs/architecture/SYSTEM_ARCHITECTURE.md](./docs/architecture/SYSTEM_ARCHITECTURE.md) — Reference pointer to this canonical document.

## 15. Open Questions

- None at documentation phase. Adapter interfaces to be defined in Phase 2.

## 16. Acceptance Criteria

- All seven layers defined with responsibilities.
- Dependencies between layers documented.
- Adapter-based integration strategy clear.
- Non-negotiable rules reflected in architecture.
- Offline operation represented as cross-layer concern.
