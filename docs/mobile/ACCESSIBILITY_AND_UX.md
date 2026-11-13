# Accessibility and UX — SachetSaarthi

## 1. Document Title

Accessibility and UX — SachetSaarthi

## 2. Purpose

This document defines accessibility and UX requirements for SachetSaarthi. The interface must serve citizens under stress, including users with disabilities, limited literacy, elderly users, and poor connectivity.

## 3. Accessibility Principles

| Principle | Description |
|-----------|-------------|
| Stress-aware | Designed for citizens under emergency stress. |
| Simple language | Very simple, easy-to-understand language. |
| Large controls | Large, readable touch targets. |
| High contrast | High-contrast visual design. |
| Short instructions | Short, actionable instructions. |
| One action at a time | Reduce cognitive load. |
| Repeat | Repeat instructions on request. |
| Multi-modal | Voice, text, audio, vibration, visual. |

## 4. Supported Accessibility Features

| Feature | Description |
|---------|-------------|
| Text instructions | Text-based guidance. |
| Audio guidance | Spoken guidance (TTS). |
| Voice interaction | Speak instead of type. |
| Visual warning indicators | Visual hazard alerts. |
| Vibration patterns | Haptic feedback for alerts. |
| Adjustable text | User-configurable text size. |
| Simple language | Simplified language mode. |
| Repeat instructions | Replay last instruction. |
| Accessibility preferences | User-configurable settings. |

## 5. Target User Groups

| User Group | Accessibility Need |
|------------|-------------------|
| Elderly users | Large text, simple navigation, clear audio. |
| Children with adults | Simple interface, adult-assisted. |
| Mobility limitations | Voice-first, minimal tapping. |
| Limited literacy | Audio guidance, simple language. |
| Poor connectivity | Offline mode, cached content. |
| Visual impairment | Screen reader, audio, vibration. |
| Hearing impairment | Text, visual indicators, vibration. |

## 6. UI Requirements

- Screen reader compatibility (TalkBack).
- High contrast mode.
- Scalable text.
- Clear hazard identification (color + icon + text).
- Large touch targets (minimum 48dp).
- Simple navigation (few taps to reach emergency info).
- One primary action per screen.

## 7. Output Modalities

| Modality | When Used |
|----------|-----------|
| Voice | Primary (voice-first) |
| Text | Alternative to voice |
| Audio | For non-readers |
| Visual | Hazard indicators, status |
| Vibration | Silent alerts, haptic feedback |

## 8. Content Guidelines

- Avoid complicated menus.
- Avoid lengthy AI answers during emergencies.
- Short instructions (one action at a time).
- Repeat capability.
- Official alert visually distinct from AI explanations.

## 9. Testing Requirements

- Screen reader testing (TalkBack).
- Switch access testing.
- High contrast testing.
- Scalable text testing.
- Voice-first usability testing.
- Offline accessibility testing.
- Multi-language accessibility testing (Hindi, English, Maithili).
- Testing with elderly and limited-literacy users.

## 10. Related Documents

- [../SYSTEM_ARCHITECTURE.md](#../../SYSTEM_ARCHITECTURE.md) — Layer 4B (Accessibility Engine), Layer 5.
- [../architecture/MODULE_RESPONSIBILITIES.md](../architecture/MODULE_RESPONSIBILITIES.md) — accessibility module.
- [./ANDROID_ARCHITECTURE.md](./ANDROID_ARCHITECTURE.md) — Android accessibility APIs.
- [./CITIZEN_APP_UX.md](./CITIZEN_APP_UX.md) — Citizen app UX.
- [../voice/VOICE_AND_LANGUAGE.md](../voice/VOICE_AND_LANGUAGE.md) — Voice accessibility.
- [../offline/OFFLINE_FIRST_ARCHITECTURE.md](../offline/OFFLINE_FIRST_ARCHITECTURE.md) — Offline accessibility.
- [NON_NEGOTIABLE_RULES.md](../../NON_NEGOTIABLE_RULES.md) — Rule 7 (privacy in accessibility features).
