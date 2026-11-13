# Voice and Language — SachetSaarthi

## 1. Document Title

Voice and Language — SachetSaarthi

## 2. Purpose

This document defines the voice and language architecture for SachetSaarthi. It covers ASR, TTS, language identification, dialect handling, and the language priorities: Hindi, English, Maithili.

## 3. Language Priorities

| Priority | Language | Code | Notes |
|----------|----------|------|-------|
| 1 | Hindi | hin | Primary |
| 2 | English | eng | Secondary |
| 3 | Maithili | mai | Important differentiator — verify support |

Maithili must NOT be treated as a simple translation of Hindi. It is a distinct language requiring real testing with native speakers.

## 4. Voice Capabilities

| Capability | Description | Status |
|------------|-------------|--------|
| ASR | Automatic Speech Recognition (speech to text) | Evaluate providers |
| TTS | Text-to-Speech (text to speech) | Evaluate providers |
| Language Identification | Detect language of speech/text | Required |
| Dialect handling | Regional dialect variation | Evaluate |
| Accent variation | Accent differences | Evaluate |
| Code-mixed | Hindi-English or other code-mixed speech | Evaluate |
| Speech confidence | Confidence scoring for ASR | Required |
| Background noise | Noise handling | Evaluate |
| Short sentences | Emergency short sentence recognition | Required |
| Voice interruption | Allow citizen to interrupt | Recommended |
| Repeat functionality | Repeat instructions on request | Required |
| Text fallback | Text input/output when voice unavailable | Required |
| Provider replacement | Speech providers abstracted behind interfaces | Required |
| Offline support | Offline ASR/TTS where device-supported | Evaluate |

## 5. Speech Providers

| Provider | Status | Notes |
|----------|--------|-------|
| BHASHINI APIs | Evaluate | Do not assume working offline Maithili ASR/TTS |
| Android SpeechRecognizer | Evaluate | Where supported by device |
| Android TextToSpeech | Evaluate | Where supported by device |
| Other providers | Evaluate | Technically and legally suitable |

Evaluate real model availability, dialect quality, licensing, privacy, and performance.

## 6. ASR Requirements

- Convert spoken input to text.
- Support Hindi, English, Maithili (subject to provider verification).
- Return speech confidence score.
- Handle background noise where possible.
- Handle short emergency sentences.
- Fall back to text input when ASR unavailable or low confidence.

## 7. TTS Requirements

- Convert system text response to speech.
- Support Hindi, English, Maithili (subject to provider verification).
- Play audio to citizen.
- Fall back to text display when TTS unavailable.

## 8. Language Identification

- Detect language of citizen input (speech or text).
- Respond in citizen's preferred language.
- Handle code-mixed conversations.
- Low-confidence detection: ask citizen to confirm language or use default.

## 9. Maithili Support

Maithili is an important project differentiator. However:

- Do not assume production-grade Maithili ASR/TTS.
- Do not treat Maithili as Hindi translation.
- Plan real testing with native speakers.
- Mark Maithili support as requiring verification until demonstrated.

## 10. Voice Accessibility

- Voice-first operation for citizens who cannot type.
- Text alternative for those who cannot speak.
- Audio alternative for those who cannot read.
- Repeat functionality.
- Adjustable speech rate where supported.

## 11. Audio Privacy

- Raw voice recordings not retained by default (Rule 7).
- Audio processed in memory where possible.
- No unnecessary audio storage.
- Audio data handled with same privacy controls as conversations.

## 12. Offline Voice Limitations

- Offline ASR/TTS limitations documented per device/provider.
- Do not claim offline voice works without device-specific testing.
- Text fallback available when voice unavailable.

## 13. Testing Requirements

- ASR accuracy tests per language (Hindi, English, Maithili).
- TTS quality tests per language.
- Language detection tests.
- Code-mixed conversation tests.
- Speech confidence threshold tests.
- Background noise tests.
- Short emergency sentence tests.
- Voice interruption tests.
- Repeat functionality tests.
- Text fallback tests.
- Maithili native-speaker testing (when provider available).
- Offline voice limitation documentation.

## 14. Related Documents

- [../SYSTEM_ARCHITECTURE.md](#../../SYSTEM_ARCHITECTURE.md) — Layer 4A (Voice Engine).
- [../architecture/MODULE_RESPONSIBILITIES.md](../architecture/MODULE_RESPONSIBILITIES.md) — voice and language modules.
- [./ASR_TTS_ARCHITECTURE.md](./ASR_TTS_ARCHITECTURE.md) — ASR/TTS technical architecture.
- [./MAITHILI_SUPPORT.md](./MAITHILI_SUPPORT.md) — Maithili-specific support.
- [ANDROID_ARCHITECTURE.md](../mobile/ANDROID_ARCHITECTURE.md) — Android speech APIs.
- [ACCESSIBILITY_AND_UX.md](../mobile/ACCESSIBILITY_AND_UX.md) — Voice accessibility.
- [OFFLINE_FIRST_ARCHITECTURE.md](../offline/OFFLINE_FIRST_ARCHITECTURE.md) — Offline voice limitations.
- [NON_NEGOTIABLE_RULES.md](../../NON_NEGOTIABLE_RULES.md) — Rule 7 (audio privacy).
- [TECH_STACK.md](../../TECH_STACK.md) — Speech technology.
