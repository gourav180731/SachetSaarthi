# ASR/TTS Architecture — SachetSaarthi

## 1. Document Title

ASR/TTS Architecture — SachetSaarthi

## 2. Purpose

This document defines the technical architecture for Automatic Speech Recognition (ASR) and Text-to-Speech (TTS) in SachetSaarthi, including provider abstraction, data flow, and offline considerations.

## 3. Provider Abstraction

Speech providers are abstracted behind interfaces:

| Interface | Purpose | Replaceable |
|-----------|---------|-------------|
| `AsrProvider` | Speech-to-text | Yes |
| `TtsProvider` | Text-to-speech | Yes |

No single speech provider is hard-coded.

## 4. ASR Data Flow

```
Citizen Audio → AsrProvider → Transcribed Text + Confidence → Language Detection → Intent Recognition
```

## 5. TTS Data Flow

```
System Response Text → Language Selection → TtsProvider → Audio Playback → Citizen
```

## 6. Voice Interaction Management

- Manages ASR/TTS state.
- Handles voice interruption (citizen can interrupt).
- Manages repeat-on-request.
- Coordinates with language detection and conversation.
- Falls back to text when voice unavailable.

## 7. Supported Languages (ASR/TTS)

| Language | ASR | TTS | Verification Status |
|----------|-----|-----|---------------------|
| Hindi | Evaluate | Evaluate | Requires verification |
| English | Evaluate | Evaluate | Requires verification |
| Maithili | Evaluate | Evaluate | Requires native-speaker testing |

## 8. Offline ASR/TTS

- Offline speech supported only where the device and provider actually support it.
- Do not claim offline Maithili ASR/TTS without testing.
- Text fallback always available when voice is unavailable.
- Offline limitations documented per device/provider.

## 9. Audio Privacy

- Raw voice recordings not retained by default.
- Audio processed in memory where possible.
- No unnecessary audio storage.
- Audio data subject to same privacy controls as conversations.

## 10. Failure Scenarios

| Failure | Impact | Recovery |
|---------|--------|----------|
| ASR unavailable | Voice input fails | Text input fallback |
| TTS unavailable | Voice output fails | Text display fallback |
| No audio hardware | Voice unusable | Text-only mode |
| Unsupported language | ASR/TTS fails | Language selection, text fallback |
| Low speech confidence | Unreliable transcription | Ask citizen to repeat or use text |

## 11. Testing Requirements

- ASR accuracy per language.
- TTS quality per language.
- Audio playback tests.
- Voice interruption tests.
- Repeat functionality tests.
- Text fallback tests.
- Offline voice limitation documentation.
- Audio privacy tests (no default retention).

## 12. Related Documents

- [../SYSTEM_ARCHITECTURE.md](#../../SYSTEM_ARCHITECTURE.md) — Layer 4A.
- [../architecture/MODULE_RESPONSIBILITIES.md](../architecture/MODULE_RESPONSIBILITIES.md) — voice and language modules.
- [./VOICE_AND_LANGUAGE.md](./VOICE_AND_LANGUAGE.md) — Voice and language requirements.
- [./MAITHILI_SUPPORT.md](./MAITHILI_SUPPORT.md) — Maithili support.
- [ANDROID_ARCHITECTURE.md](../mobile/ANDROID_ARCHITECTURE.md) — Android SpeechRecognizer/TextToSpeech.
- [OFFLINE_FIRST_ARCHITECTURE.md](../offline/OFFLINE_FIRST_ARCHITECTURE.md) — Offline voice.
- [PRIVACY_AND_DATA_PROTECTION.md](../security/PRIVACY_AND_DATA_PROTECTION.md) — Audio privacy.
- [NON_NEGOTIABLE_RULES.md](../../NON_NEGOTIABLE_RULES.md) — Rule 7.
