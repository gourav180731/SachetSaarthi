# Conversation Design — SachetSaarthi

## 1. Document Title

Conversation Design — SachetSaarthi

## 2. Purpose

This document defines the conversation design principles for SachetSaarthi's citizen conversational assistance. It covers conversation context, response style, language handling, safety boundaries, and escalation.

## 3. Conversation Principles

| Principle | Description |
|-----------|-------------|
| Voice-first | Citizens speak naturally instead of typing. |
| Short responses | Responses are short and understandable during emergencies. |
| One action at a time | Avoid overwhelming citizens with multiple instructions. |
| Safe over complete | Safety prioritized over conversational completeness. |
| No invented info | Never invent shelter, rescue, routes, helplines, government data. |
| Context-aware | Maintain relevant context across follow-up questions. |
| Multilingual | Hindi, English, Maithili support. |
| Accessible | Simple language, repeat instructions, audio/text alternatives. |

## 4. Conversation Context

The system maintains:
- Previous citizen questions (session-scoped).
- The current alert being discussed.
- The hazard type.
- Citizen-provided circumstances (e.g., children, mobility limitations, no vehicle).
- Language preference.
- Current conversation state.

Context is limited to the session; no unnecessary personal information retained indefinitely.

## 5. Example Conversation (Hindi)

**Citizen:** "पानी बहुत तेजी से बढ़ रहा है, अब मैं क्या करूँ?"  
(The water is rising very fast, what should I do now?)

**System:** Understands the flood alert, retrieves official instructions, provides short safe response in Hindi.

**Citizen:** "मेरे साथ दो बच्चे हैं।"  
(I have two children with me.)

**System:** Factors children into guidance (without inventing rescue/shelter info).

**Citizen:** "मेरी माँ चल नहीं सकती।"  
(My mother cannot walk.)

**System:** Considers mobility limitation; if no verified info, states limitation and directs to official help.

**Citizen:** "क्या मुझे अभी घर छोड़ देना चाहिए?"  
(Should I leave my home now?)

**System:** Provides grounded instruction from the alert if available; otherwise explains limitation.

**Citizen:** "मेरे पास गाड़ी नहीं है।"  
(I don't have a vehicle.)

**System:** Considers lack of vehicle; does not invent transport or evacuation routes.

## 6. Response Style

- Short sentences.
- Simple language.
- Direct and actionable (when verified info available).
- Clearly distinguishes official alert instructions from AI-generated explanations.
- States limitations when info unavailable.

## 7. Safety Boundaries in Conversation

The conversation must never:
- Invent shelter availability.
- Promise rescue teams.
- Specify evacuation routes without verified evidence.
- Provide unverified helpline numbers.
- Make weather or hazard severity claims.
- Claim delivery when no communication medium available.

When info is unavailable: explain limitation, provide verified general guidance only if appropriate, direct to verified official contact.

## 8. Escalation in Conversation

When the citizen needs official assistance or the question is beyond system capability:
- Direct to verified official contact or emergency service (if available).
- Record safety event without unnecessary PII collection.
- Do not invent contact information.

## 9. Language Handling

- Detect citizen language (Hindi, English, Maithili).
- Respond in citizen's preferred language.
- Maithili not treated as simple Hindi translation.
- Code-mixed conversations handled where supported.
- Speech confidence considered; text fallback available.

## 10. Accessibility in Conversation

- Repeat instructions on request.
- Adjustable text size.
- Audio and text alternatives.
- Simple language mode.
- Visual and vibration indicators.

## 11. Testing Requirements

- Conversation context retention tests.
- Follow-up question handling tests.
- Multi-language conversation tests.
- Safety boundary tests (no invented info).
- Escalation trigger tests.
- Response length and simplicity tests.
- Accessibility conversation tests.

## 12. Related Documents

- [../SYSTEM_ARCHITECTURE.md](#../../SYSTEM_ARCHITECTURE.md) — Layer 3 (Conversation Context), Layer 5.
- [../architecture/MODULE_RESPONSIBILITIES.md](../architecture/MODULE_RESPONSIBILITIES.md) — conversation, intent, escalation modules.
- [./AI_ARCHITECTURE.md](./AI_ARCHITECTURE.md) — Overall AI architecture.
- [./AI_SAFETY_AND_GOVERNANCE.md](./AI_SAFETY_AND_GOVERNANCE.md) — Safety validation.
- [./RAG_ARCHITECTURE.md](./RAG_ARCHITECTURE.md) — Knowledge retrieval for conversation.
- [CITIZEN_APP_UX.md](../mobile/CITIZEN_APP_UX.md) — Citizen app UX.
- [ACCESSIBILITY_AND_UX.md](../mobile/ACCESSIBILITY_AND_UX.md) — Accessibility.
- [VOICE_AND_LANGUAGE.md](../voice/VOICE_AND_LANGUAGE.md) — Voice and language.
- [NON_NEGOTIABLE_RULES.md](../../NON_NEGOTIABLE_RULES.md) — Rule 5.
