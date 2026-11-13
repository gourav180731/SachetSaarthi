# Maithili Support — SachetSaarthi

## 1. Document Title

Maithili Support — SachetSaarthi

## 2. Purpose

This document defines Maithili language support for SachetSaarthi. Maithili is Priority 3 and an important project differentiator. It must not be treated as a simple translation of Hindi.

## 3. Maithili Status

**NOT AVAILABLE (unverified).** Maithili ASR/TTS support has not been verified. Real model availability, dialect quality, and native-speaker testing are required before claiming Maithili support.

## 4. Requirements

| Requirement | Description | Status |
|-------------|-------------|--------|
| Maithili ASR | Speech recognition in Maithili | Requires verification |
| Maithili TTS | Text-to-speech in Maithili | Requires verification |
| Maithili text | Text input/output in Maithili | Planned |
| Maithili language ID | Detect Maithili vs Hindi | Requires verification |
| Maithili script support | Devanagari / Tirhuta script | Requires verification |
| Native speaker testing | Validation by Maithili native speakers | Required before production |

## 5. Key Distinctions

- Maithili is NOT Hindi. Different grammar, vocabulary, pronunciation.
- Maithili is NOT a simple translation of Hindi content.
- Maithili may use Devanagari script (and historically Tirhuta).
- Code-mixing with Hindi is common; must be handled.

## 6. Provider Evaluation

Evaluate whether candidate speech providers support Maithili:
- Model availability for Maithili ASR.
- Model availability for Maithili TTS.
- Dialect quality.
- Licensing and privacy.
- Performance.

**Do not assume BHASHINI or any provider supports working offline Maithili ASR/TTS.**

## 7. Development Approach

1. Document Maithili as a planned language (Priority 3).
2. Evaluate providers for Maithili support.
3. If provider supports Maithili: implement and test with native speakers.
4. If provider does not support Maithili: document limitation; text fallback in Maithili may still be possible via translation (clearly marked as unverified).
5. Mark Maithili support as "Requires verification" until demonstrated through testing.

## 8. Testing Requirements

- Maithili ASR accuracy testing with native speakers.
- Maithili TTS quality testing with native speakers.
- Maithili language identification testing.
- Code-mixed (Maithili-Hindi) testing.
- Native speaker validation before any production claim.

## 9. Claims Restriction

- Do NOT claim production-grade Maithili recognition until demonstrated through testing.
- Do NOT claim offline Maithili ASR/TTS without device-specific testing.
- Mark all Maithili capabilities as "Requires verification" until tested.

## 10. Related Documents

- [./VOICE_AND_LANGUAGE.md](./VOICE_AND_LANGUAGE.md) — Voice and language priorities.
- [./ASR_TTS_ARCHITECTURE.md](./ASR_TTS_ARCHITECTURE.md) — ASR/TTS architecture.
- [../SYSTEM_ARCHITECTURE.md](#../../SYSTEM_ARCHITECTURE.md) — Layer 4A (Voice Engine).
- [../architecture/MODULE_RESPONSIBILITIES.md](../architecture/MODULE_RESPONSIBILITIES.md) — voice and language modules.
- [ANDROID_ARCHITECTURE.md](../mobile/ANDROID_ARCHITECTURE.md) — Android speech APIs.
- [TECH_STACK.md](../../TECH_STACK.md) — Speech technology evaluation.
- [NON_NEGOTIABLE_RULES.md](../../NON_NEGOTIABLE_RULES.md) — No false claims about Maithili support.
- [AGENTS.md](../../AGENTS.md) — No scope drift / false claims.
