# AI Architecture — SachetSaarthi

## 1. Document Title

AI Architecture — SachetSaarthi

## 2. Purpose

This document defines the AI architecture for SachetSaarthi, covering the Emergency Intelligence Engine submodules and their interactions. It establishes AI as an assistance component, not an authority issuing government instructions.

## 3. AI Role Statement

AI is an **assistance component**, not an authority. It does not issue government instructions. It helps citizens understand official alerts and receive safe, contextual guidance. Safety is prioritized over conversational completeness.

## 4. Emergency Intelligence Engine — Submodules

The Layer 3 Emergency Intelligence Engine contains these submodules:

| # | Submodule | Responsibility |
|---|-----------|----------------|
| 1 | Intent Recognition | Classify citizen intent, extract entities |
| 2 | Conversation Context Management | Maintain session context across turns |
| 3 | Verified RAG | Retrieve approved knowledge with source attribution |
| 4 | Emergency Knowledge Repository | Store approved emergency knowledge documents |
| 5 | GIS Integration | Geographic alert matching, location-based context |
| 6 | Safety Validation Engine | Validate responses for safety, groundedness, relevance |
| 7 | Response Generation | Generate grounded, safe responses |
| 8 | Escalation Decision Engine | Decide when to escalate to official services |

## 5. AI Data Flow

```mermaid
flowchart TD
    Citizen[Citizen Message] --> ASR[ASR: Speech to Text]
    ASR --> LangID[Language Detection]
    LangID --> Intent[Intent Recognition]
    Intent --> Ctx[Conversation Context]
    Ctx --> AlertCtx[Alert Context Retrieval]
    AlertCtx --> RAG[Verified RAG Retrieval]
    RAG --> Knowledge[Emergency Knowledge Repository]
    Knowledge --> Gen[Response Generation]
    Gen --> Safety[Safety Validation Engine]
    Safety -->|Pass| Escalation[Escalation Decision Engine]
    Safety -->|Block| Blocked[Blocked - Safe Fallback]
    Blocked --> Citizen
    Escalation -->|Escalate| Official[Official Contact / Emergency Service]
    Escalation -->|No Escalation| TTS[Response to Citizen]
    TTS --> TTS2[TTS: Text to Speech]
    TTS2 --> Citizen
    
    style Safety fill:#ff9,stroke:#333
    style Blocked fill:#f99,stroke:#333
    style Official fill:#9f9,stroke:#333
```

## 6. AI Principles

| Principle | Description |
|-----------|-------------|
| Safety first | Safety prioritized over conversational completeness. |
| No invented information | Never invent shelter, rescue, routes, helplines, government data. |
| Verified RAG | Only approved knowledge sources used. |
| Source attribution | Every response traceable to verified sources. |
| Provider independence | LLM and embedding providers abstracted behind interfaces. |
| Prompt injection protection | All external data treated as untrusted. |
| Context-limited retention | No unnecessary personal information retained indefinitely. |

## 7. Provider Independence

AI providers must be replaceable through interfaces:

| Component | Interface | Replaceable |
|-----------|-----------|-------------|
| LLM | `LlmProvider` | Yes |
| Embeddings | `EmbeddingProvider` | Yes |

No single external model provider is hard-coded.

## 8. Safety Validation

The Safety Validation Engine checks every response:
- Is the answer supported by trusted information?
- Is it relevant to the current alert?
- Is the alert expired or cancelled?
- Is the advice potentially dangerous?
- Is the system making an unsupported claim?
- Does the citizen need official assistance?
- Is the question beyond the system's capability?

If confidence is insufficient: do not guess, explain limitation, direct to verified official contact, record safety event.

## 9. Context Management

The system understands:
- Previous citizen questions (session-scoped).
- The current alert.
- The hazard type.
- Citizen-provided circumstances (e.g., children, mobility limitations).
- Language preference.
- Current conversation state.

Personal information is not retained indefinitely.

## 10. Related Documents

- [SYSTEM_ARCHITECTURE.md](#../../SYSTEM_ARCHITECTURE.md) — Layer 3 responsibilities.
- [../architecture/MODULE_RESPONSIBILITIES.md](../architecture/MODULE_RESPONSIBILITIES.md) — intent, conversation, knowledge, rag, ai-provider, safety, gis, escalation modules.
- [./RAG_ARCHITECTURE.md](./RAG_ARCHITECTURE.md) — RAG architecture details.
- [./KNOWLEDGE_MANAGEMENT.md](./KNOWLEDGE_MANAGEMENT.md) — Knowledge management.
- [./CONVERSATION_DESIGN.md](./CONVERSATION_DESIGN.md) — Conversation design.
- [./AI_SAFETY_AND_GOVERNANCE.md](./AI_SAFETY_AND_GOVERNANCE.md) — AI safety and governance.
- [./MODEL_PROVIDER_STRATEGY.md](./MODEL_PROVIDER_STRATEGY.md) — Model provider strategy.
- [NON_NEGOTIABLE_RULES.md](../../NON_NEGOTIABLE_RULES.md) — Rule 5.
