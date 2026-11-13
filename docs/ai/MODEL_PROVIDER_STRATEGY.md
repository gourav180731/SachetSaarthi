# Model Provider Strategy — SachetSaarthi

## 1. Document Title

Model Provider Strategy — SachetSaarthi

## 2. Purpose

This document defines the strategy for LLM and embedding model provider integration. Providers are abstracted behind interfaces and are replaceable. No single provider is hard-coded.

## 3. Provider Independence

| Component | Interface | Replaceable |
|-----------|-----------|-------------|
| LLM | `LlmProvider` | Yes |
| Embeddings | `EmbeddingProvider` | Yes |

## 4. Provider Selection Criteria

Providers are evaluated on:
- Language support (Hindi, English, Maithili).
- Safety and grounding capabilities.
- Privacy and data handling.
- Licensing and legal suitability.
- Performance and latency.
- Cost.
- Availability in India.

**Do not assume any provider supports Maithili.** Maithili support must be verified through real model availability and native-speaker testing.

## 5. Provider Strategy

- Providers are configured via `provider_configurations` (not hard-coded).
- Provider selection can be changed without code changes (configuration-driven).
- Failover between providers supported where appropriate.
- Provider API keys managed through secret management (never hard-coded, never logged).

## 6. Untreated Assumptions

- No specific LLM provider is selected at documentation phase.
- No specific embedding provider is selected at documentation phase.
- Provider capabilities (especially Maithili) are marked as requiring verification.

## 7. Related Documents

- [../SYSTEM_ARCHITECTURE.md](#../../SYSTEM_ARCHITECTURE.md) — Layer 3 (ai-provider module).
- [../architecture/MODULE_RESPONSIBILITIES.md](../architecture/MODULE_RESPONSIBILITIES.md) — ai-provider module.
- [./AI_ARCHITECTURE.md](./AI_ARCHITECTURE.md) — Overall AI architecture.
- [./RAG_ARCHITECTURE.md](./RAG_ARCHITECTURE.md) — Embedding provider for RAG.
- [./AI_SAFETY_AND_GOVERNANCE.md](./AI_SAFETY_AND_GOVERNANCE.md) — Safety validation.
- [DATA_DICTIONARY.md](../backend/DATA_DICTIONARY.md) — provider_configurations entity.
- [TECH_STACK.md](../../TECH_STACK.md) — AI and RAG technology.
- [DEPENDENCY_POLICY.md](../../DEPENDENCY_POLICY.md) — Version policy.
- [NON_NEGOTIABLE_RULES.md](../../NON_NEGOTIABLE_RULES.md) — Rule 5.
