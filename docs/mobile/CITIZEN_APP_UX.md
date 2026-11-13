# Citizen App UX — SachetSaarthi

## 1. Document Title

Citizen App UX — SachetSaarthi

## 2. Purpose

This document defines the user experience design for the SachetSaarthi citizen Android application. The interface is designed for citizens under stress during emergencies.

## 3. Design Principles

| Principle | Description |
|-----------|-------------|
| Simple language | Very simple, easy-to-understand language. |
| Large controls | Large, readable touch targets. |
| High contrast | High-contrast visual design. |
| Clear hazard | Hazard type clearly identified. |
| Short instructions | Short, actionable instructions. |
| One action at a time | Avoid overwhelming citizens. |
| Repeat | Instructions repeatable on request. |
| Voice-first | Speak instead of type (with text fallback). |
| Text alternative | Text for those who cannot use voice. |
| Audio alternative | Audio for those who cannot read. |
| Vibration/visual | Vibration and visual indicators. |

## 4. Key User Flows

### 4.1 View Active Alerts
1. Citizen opens app.
2. Sees list of active alerts relevant to their area.
3. Selects an alert to view details.

### 4.2 Understand Alert Instructions
1. Citizen views alert detail.
2. Reads official instructions (clearly marked as official).
3. Reads AI-generated explanation (clearly marked as AI explanation).
4. Distinction between official and AI content is visible.

### 4.3 Ask a Question
1. Citizen taps voice or text input.
2. Speaks or types question.
3. System processes and responds.
4. Response delivered as text and/or speech.
5. Citizen can ask follow-up questions.

### 4.4 Offline Access
1. App detects no/weak connectivity.
2. Shows cached alerts and instructions.
3. Citizen can read cached content.
4. Outgoing messages stored as "pending."
5. Citizen shown: "Message not sent — will sync when connection returns."

## 5. Visual Distinction

| Content Type | Visual Treatment |
|--------------|------------------|
| Official alert | Clearly marked as official government alert |
| AI explanation | Clearly marked as AI-generated explanation |
| AI guidance | Clearly marked, with safety caveats |

The original official alert must remain identifiable and distinguishable from AI-generated explanations.

## 6. Accessibility Considerations

- Elderly users: large text, simple navigation.
- Children accompanied by adults: simple interface.
- Mobility limitations: voice-first, minimal tapping.
- Limited literacy: audio guidance, simple language.
- Poor network: offline mode, cached content.
- Visual impairment: screen reader, audio, vibration.
- Hearing impairment: text, visual indicators, vibration.

## 7. Emergency Context Design

- Citizens under stress: reduce cognitive load.
- No complicated menus.
- No lengthy AI answers.
- One primary action per screen.
- Clear hazard identification (flood, earthquake, cyclone, etc.).
- Prominent emergency actions.

## 8. Language Selection

- Hindi, English, Maithili.
- Language preference remembered per session.
- Clear language selector.

## 9. Testing Requirements

- UX testing with diverse users (elderly, limited literacy, mobility limitations).
- Accessibility testing (TalkBack, switch access).
- Stress-simulation UX testing.
- Offline UX testing.
- Multi-language UX testing.
- Screen reader testing.

## 10. Related Documents

- [../SYSTEM_ARCHITECTURE.md](#../../SYSTEM_ARCHITECTURE.md) — Layer 5, Layer 4B (Accessibility).
- [../architecture/MODULE_RESPONSIBILITIES.md](../architecture/MODULE_RESPONSIBILITIES.md) — accessibility module.
- [./ANDROID_ARCHITECTURE.md](./ANDROID_ARCHITECTURE.md) — Android technical architecture.
- [./ACCESSIBILITY_AND_UX.md](./ACCESSIBILITY_AND_UX.md) — Accessibility details.
- [../voice/VOICE_AND_LANGUAGE.md](../voice/VOICE_AND_LANGUAGE.md) — Voice and language.
- [../offline/OFFLINE_FIRST_ARCHITECTURE.md](../offline/OFFLINE_FIRST_ARCHITECTURE.md) — Offline mode UI.
- [NON_NEGOTIABLE_RULES.md](../../NON_NEGOTIABLE_RULES.md) — Rule 5 (no invented info).
