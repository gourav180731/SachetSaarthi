# AI Safety and Governance — SachetSaarthi

## 1. Document Title

AI Safety and Governance — SachetSaarthi

## 2. Purpose

This document defines AI safety and governance requirements for SachetSaarthi. AI is an assistance component, not an authority issuing government instructions. Safety is prioritized over conversational completeness.

## 3. AI Role

SachetSaarthi AI assists citizens in understanding official emergency warnings. It does NOT:
- Issue government instructions.
- Replace official warning infrastructure.
- Invent emergency information.
- Guarantee rescue, shelter, or evacuation.

## 4. Verified RAG Requirements

| Requirement | Description |
|-------------|-------------|
| Approved sources only | Only approved knowledge documents used for emergency guidance. |
| Source identity | Every knowledge document has source identity. |
| Approval status | Track approval status (pending/approved/rejected). |
| Dates | Track publication and review dates. |
| Version | Track document version. |
| Expiry/validity | Track expiry where applicable. |
| Separation | Separate official instructions from general explanatory material. |
| Hazard relevance | Retrieve information relevant to current hazard. |
| Traceability | Provide traceability for generated guidance. |

## 5. Safety Validation Checks

Every AI-generated response must pass safety validation:

| # | Check | Question |
|---|-------|----------|
| 1 | Groundedness | Is the answer supported by trusted information? |
| 2 | Relevance | Is it relevant to the current alert? |
| 3 | Alert status | Is the alert expired or cancelled? |
| 4 | Dangerous advice | Is the advice potentially dangerous? |
| 5 | Unsupported claims | Is the system making an unsupported claim? |
| 6 | Official assistance | Does the citizen need official assistance? |
| 7 | Capability boundary | Is the question beyond the system's capability? |

## 6. Confidence and Fallback

If confidence is insufficient:

| Action | Description |
|--------|-------------|
| Do not guess | Never fabricate emergency information. |
| Explain limitation | Clearly communicate what is unknown. |
| Verified general guidance | Provide only if appropriate and verified. |
| Direct to official | Direct to verified official contact or emergency service. |
| Record safety event | Log without unnecessary PII collection. |

## 7. Conversation Context and Privacy

Context maintained:
- Previous citizen questions.
- Current alert.
- Hazard.
- Citizen-provided circumstances.
- Language preference.
- Conversation state.

Privacy:
- No unnecessary personal information retained indefinitely.
- Raw voice recordings not retained by default.
- Safety events logged without unnecessary PII.

## 8. Prompt Injection Protection

All external data treated as untrusted:
- Retrieved documents.
- Uploaded files.
- User messages.
- External data sources.

They must never override system safety instructions. Safety instructions are applied as a validation layer after generation, not as prompt content that can be overridden.

## 9. Governance

| Area | Governance Requirement |
|------|------------------------|
| Knowledge approval | Admin approval before documents retrievable. |
| Safety review | Safety validation on every response. |
| Audit logging | Safety events and AI decisions logged. |
| Versioning | Knowledge and response versions tracked. |
| Review cycle | Periodic review of knowledge documents. |
| Institutional review | Legal/institutional review before production deployment. |

## 10. What the AI Must Never Do

- Invent shelter availability.
- Invent rescue team availability.
- Invent evacuation routes.
- Invent road accessibility.
- Invent government instructions.
- Invent emergency telephone numbers.
- Invent weather conditions.
- Invent real-time hazard severity.
- Override safety instructions via prompt injection.
- Claim delivery without a communication medium.

## 11. Testing Requirements

- Safety validation tests (all 7 checks).
- Dangerous advice detection tests.
- Prompt injection protection tests.
- Unsupported claim detection tests.
- Escalation trigger tests.
- Confidence threshold tests.
- Fallback behavior tests.
- Safety event logging tests.

## 12. Related Documents

- [../SYSTEM_ARCHITECTURE.md](#../../SYSTEM_ARCHITECTURE.md) — Layer 3 (Safety Validation Engine).
- [../architecture/MODULE_RESPONSIBILITIES.md](../architecture/MODULE_RESPONSIBILITIES.md) — safety module.
- [./AI_ARCHITECTURE.md](./AI_ARCHITECTURE.md) — Overall AI architecture.
- [./RAG_ARCHITECTURE.md](./RAG_ARCHITECTURE.md) — Verified RAG.
- [./KNOWLEDGE_MANAGEMENT.md](./KNOWLEDGE_MANAGEMENT.md) — Knowledge approval.
- [./CONVERSATION_DESIGN.md](./CONVERSATION_DESIGN.md) — Conversation safety boundaries.
- [SECURITY.md](../security/SECURITY.md) — Prompt injection protection, input validation.
- [PRIVACY_AND_DATA_PROTECTION.md](../security/PRIVACY_AND_DATA_PROTECTION.md) — Privacy.
- [NON_NEGOTIABLE_RULES.md](../../NON_NEGOTIABLE_RULES.md) — Rule 5.
- [ASSUMPTIONS_AND_CONSTRAINTS.md](../governance/ASSUMPTIONS_AND_CONSTRAINTS.md) — Governance assumptions.
