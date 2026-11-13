# Project Overview — SachetSaarthi

## 1. Document Title

Project Overview — SachetSaarthi

## 2. Purpose

This document describes the identity, vision, and purpose of the SachetSaarthi project. It establishes what the project is, what problem it solves, and who it serves.

## 3. Project Identity

| Field | Value |
|-------|-------|
| Project name | SachetSaarthi |
| Full name | AI-Powered Voice-First Conversational Emergency Assistance System |
| Nature | Complementary citizen-assistance conversational layer |
| Intended recipient | Centre for Development of Telematics (C-DOT) |
| Development principle | Documentation first, development later |
| Primary languages | Hindi, English, Maithili |
| Primary interface | Voice-first (with text fallback) |
| Primary platform | Android (Java), Java backend (Spring Boot) |

## 4. Problem Statement

India's official emergency warning infrastructure (C-DOT, NDMA, SACHET, CAP-based sources) distributes emergency alerts to citizens. However, receiving an alert is not the same as understanding it. Citizens may:

- Not understand the language or terminology of the alert.
- Not know what specific actions to take for their situation.
- Need to ask follow-up questions (e.g., "I have two children," "my mother cannot walk," "should I leave now?").
- Lack internet connectivity at the moment of emergency.
- Have accessibility needs (audio, text, vibration, visual indicators).

SachetSaarthi addresses this gap by adding a conversational assistance layer that helps citizens understand official warnings and receive safe, contextual guidance.

## 5. Core Vision

Existing official warning systems distribute emergency alerts. SachetSaarthi adds a conversational assistance layer that helps citizens understand what those alerts mean and what actions they should consider taking.

**Example scenario:**

A citizen receives an official flood warning and opens SachetSaarthi, asking:

> "पानी बहुत तेजी से बढ़ रहा है, अब मैं क्या करूँ?"  
> (The water is rising very fast, what should I do now?)

The system understands:
- Which alert the citizen is referring to.
- What hazard is involved.
- What instructions were included in the original alert.
- What the citizen has already said.
- Which verified emergency guidance is applicable.

It provides a short, safe response in the citizen's preferred language. The citizen can continue with follow-up questions about their specific circumstances.

## 6. Citizen Capabilities

Citizens should be able to:

- View active alerts.
- Understand official instructions included in alerts.
- Ask questions about alerts in natural language.
- Speak naturally instead of typing.
- Communicate in Hindi, English, and Maithili.
- Ask follow-up questions and maintain conversation context.
- Receive short, understandable instructions.
- Access approved emergency guidance when internet connectivity is weak or unavailable.
- Access accessibility features (audio, text, vibration, visual assistance).
- Reach authorized emergency support channels where available.

## 7. What SachetSaarthi Must Never Become

- A replacement for official warning infrastructure.
- A generic chatbot.
- A standalone emergency alert application.
- A source of invented emergency information (shelter, rescue, routes, helplines).

## 8. Scope Boundaries

**In scope:**
- Conversational assistance layer over official alerts.
- Manual alert ingestion during development (temporary).
- CAP 1.2 alert parsing and normalization.
- Verified RAG-based emergency guidance.
- Voice-first interaction (ASR/TTS).
- Offline and low-connectivity operation.
- Accessibility features.
- Admin interface for alert management.
- Future adapter-based C-DOT integration.

**Out of scope:**
- Official alert distribution/dissemination.
- Replacing C-DOT, NDMA, SACHET, or CAP infrastructure.
- Inventing emergency information.
- Route recommendation without verified evidence.
- Permanent coupling to manual alert inputs.

## 9. Key Stakeholders

- Citizens receiving emergency warnings.
- Emergency management officials (NDMA, SDMA, district authorities).
- C-DOT (technical integration partner, eventual handover recipient).
- Developers and contributors building SachetSaarthi.

## 10. Success Criteria

- Citizens can understand an official alert through conversation.
- Responses are grounded in verified knowledge, never invented.
- Offline access to cached alerts and instructions works.
- Voice interaction works in Hindi, English, and Maithili.
- Accessibility needs are met.
- Official alert infrastructure remains independent of SachetSaarthi.
- Future C-DOT integration requires adapter-only changes.

## 11. Related Documents

- [PROJECT_SCOPE.md](./PROJECT_SCOPE.md) — Detailed in-scope and out-of-scope boundaries.
- [NON_NEGOTIABLE_RULES.md](./NON_NEGOTIABLE_RULES.md) — Hard project rules.
- [SYSTEM_ARCHITECTURE.md](./SYSTEM_ARCHITECTURE.md) — System architecture.
- [TECH_STACK.md](./TECH_STACK.md) — Technology stack.
