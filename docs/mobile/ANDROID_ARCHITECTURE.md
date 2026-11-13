# Android Architecture — SachetSaarthi

## 1. Document Title

Android Architecture — SachetSaarthi

## 2. Purpose

This document defines the Android application architecture for SachetSaarthi's citizen conversational assistance interface. Java-based Android application is the initial implementation preference.

## 3. Platform and Language

| Field | Value |
|-------|-------|
| IDE | Android Studio |
| Language | Java (initial implementation preference) |
| Minimum SDK | To be determined (PENDING DECISION) |
| Target SDK | Latest stable (PENDING DECISION) |

## 4. Architecture Pattern

Modular architecture within a single Android application. No unnecessary microservices.

Layers:
- Presentation (UI/Activities/Fragments/ViewModels).
- Domain (use cases, business logic).
- Data (repositories, Room database, Retrofit/OkHttp APIs).

## 5. Core Components

| Component | Technology | Purpose |
|-----------|------------|---------|
| Local persistence | Room | Encrypted local database |
| Background sync | WorkManager | Periodic and event-driven sync |
| Networking | Retrofit or OkHttp | REST API calls to backend |
| Speech input | Android SpeechRecognizer | Where supported |
| Speech output | Android TextToSpeech | Where supported |
| Accessibility | Android accessibility APIs | Screen reader, etc. |
| Location | Android Location API | Permission-based |
| UI | Native Android Views | Simple, accessible UI |

## 6. Key Screens

| Screen | Purpose |
|--------|---------|
| Alert list | View active alerts |
| Alert detail | Understand alert instructions |
| Conversation | Ask questions (voice/text) |
| Settings | Language, accessibility preferences |
| Offline status | Show connectivity and cached content |

## 7. Offline Support

- Room local database for cached alerts and knowledge.
- WorkManager for background synchronization when connectivity returns.
- Pending message queue for offline outgoing messages.
- Local speech where device-supported.

## 8. Accessibility

- Screen reader compatibility (TalkBack).
- Large, readable controls.
- High contrast.
- Simple language.
- Vibration and visual indicators.
- Adjustable text.

## 9. Location

- Permission-based location access.
- Approximate vs precise location handling.
- Location used only for alert matching (not tracking).
- User confirmation where necessary.

## 10. Voice

- Android SpeechRecognizer for ASR (where supported).
- Android TextToSpeech for TTS (where supported).
- Hindi, English, Maithili (subject to provider/device support).
- Text fallback when voice unavailable.

## 11. Failure Handling

- Network errors: show offline mode, queue messages.
- Speech errors: fallback to text.
- Location errors: use approximate or user-confirmed location.
- Database errors: graceful degradation.

## 12. Security

- No credentials stored in plaintext.
- Encrypted local database (Room with encryption).
- No PII in logs.
- API calls over HTTPS only.

## 13. Testing Requirements

- Android unit tests (JUnit).
- UI tests (Espresso).
- Room database tests.
- Network error handling tests.
- Accessibility tests (TalkBack).
- Speech API tests (where supported).
- Offline mode tests.

## 14. Related Documents

- [../SYSTEM_ARCHITECTURE.md](#../../SYSTEM_ARCHITECTURE.md) — Layer 5 (Citizen Conversational Assistance).
- [../architecture/MODULE_RESPONSIBILITIES.md](../architecture/MODULE_RESPONSIBILITIES.md) — offline-sync, accessibility modules.
- [./CITIZEN_APP_UX.md](./CITIZEN_APP_UX.md) — Citizen app UX design.
- [./ACCESSIBILITY_AND_UX.md](./ACCESSIBILITY_AND_UX.md) — Accessibility and UX.
- [../voice/VOICE_AND_LANGUAGE.md](../voice/VOICE_AND_LANGUAGE.md) — Voice and language.
- [../location/GIS_AND_LOCATION.md](../location/GIS_AND_LOCATION.md) — GIS and location.
- [../offline/OFFLINE_FIRST_ARCHITECTURE.md](../offline/OFFLINE_FIRST_ARCHITECTURE.md) — Offline architecture.
- [TECH_STACK.md](../../TECH_STACK.md) — Android technology stack.
- [DEPENDENCY_POLICY.md](../../DEPENDENCY_POLICY.md) — Version policy.
