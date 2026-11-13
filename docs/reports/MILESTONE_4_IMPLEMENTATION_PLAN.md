# Milestone 4 Implementation Plan — AI-Powered RAG Response Engine

## 1. Document Title

Milestone 4 Implementation Plan — AI-Powered Retrieval-Augmented Generation (RAG) Response Engine

## 2. Purpose and Architecture Overview

This document specifies the architecture, components, API contracts, security controls, and testing strategy for Milestone 4 of SachetSaarthi.

Milestone 4 implements an AI-powered RAG response engine that accepts citizen questions, processes Unicode text (English, Hindi, Maithili), determines emergency intent, resolves authoritative official alert context, retrieves approved emergency knowledge, constructs safe prompts with strict boundaries, generates grounded responses via a provider-independent LLM layer, validates outputs against prompt leakage and fabricated citations, and attaches verifiable source provenance.

## 3. Scope Boundaries

### In Scope
1. **Question Processing:** Safe Unicode normalization, length validation, whitespace sanitization.
2. **Language Metadata:** Detection for English, Hindi, and Maithili; handling explicit `preferredLanguage`.
3. **Intent Classification:** 17 emergency categories covering specific hazards, actions, vulnerable groups, and emergency helplines.
4. **Official Alert Integration:** Context resolution for active, expired, cancelled, and unverified alerts.
5. **Knowledge Retrieval:** Integration with `KnowledgeRetrievalService` using exact substring and token-aware keyword matching over approved, valid chunks.
6. **Context Assembly:** Defense-in-depth isolation between system rules, official alerts, and untrusted reference documents.
7. **LLM Provider Abstraction:** Interface-driven model integration supporting local Ollama (`qwen2.5:3b`) and deterministic `TestLlmProvider`.
8. **Grounded Response Generation:** Enforced grounding in retrieved facts; explicit limitation handling when knowledge is insufficient.
9. **Source Provenance:** Automatic construction of source metadata records from database records; rejection of invalid citations.
10. **Response Validation:** Length checks, citation validation, and prompt-leakage prevention.
11. **REST APIs:** `POST /api/v1/ai/ask`, `GET /api/v1/ai/health`, `GET /api/v1/ai/providers/status`.

### Out of Scope (Deferred to Later Milestones)
- Multi-turn conversation sessions and conversation database persistence (Phase 5).
- Voice processing: Speech-to-Text (ASR) and Text-to-Speech (TTS) (Phase 6).
- Android mobile client application (Phase 5).
- Web administration UI (Phase 11).
- Offline device sync protocol (Phase 7).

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

## 5. API Contracts

### POST /api/v1/ai/ask
Accepts citizen question and returns grounded response.

**Request:**
```json
{
  "question": "What should I do during a flood?",
  "alertId": "3fa85f64-5717-4562-b3fc-2c963f66afa6",
  "preferredLanguage": "en"
}
```

**Response:**
```json
{
  "requestId": "UUID",
  "status": "ANSWERED",
  "language": "en",
  "intent": "FLOOD_GUIDANCE",
  "answer": "Move immediately to higher ground and avoid walking through moving water.",
  "alertContext": {
    "alertId": "3fa85f64-5717-4562-b3fc-2c963f66afa6",
    "status": "ACTIVE",
    "event": "Flood",
    "headline": "Flash Flood Warning",
    "effectiveTime": "2026-11-03T10:00:00Z",
    "expiryTime": "2026-11-03T18:00:00Z",
    "expired": false,
    "cancelled": false
  },
  "sources": [
    {
      "sourceId": "UUID",
      "title": "National Flood Response Guidelines",
      "versionId": "UUID",
      "page": 3,
      "section": "Evacuation Protocol",
      "sourceType": "knowledge_base",
      "validityStatus": "APPROVED"
    }
  ],
  "limitations": [],
  "provider": "ollama",
  "model": "qwen2.5:3b",
  "generatedAt": "2026-11-03T14:40:00Z"
}
```
