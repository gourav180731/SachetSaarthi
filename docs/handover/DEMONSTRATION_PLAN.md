# Demonstration Plan — SachetSaarthi

## 1. Document Title

Demonstration Plan — SachetSaarthi

## 2. Purpose

This document defines the demonstration plan for SachetSaarthi, used for the C-DOT handover and project demonstration.

## 3. Demonstration Scenario

A citizen receives an official flood warning and uses SachetSaarthi to understand it and ask follow-up questions.

## 4. Demonstration Steps

| # | Step | Description |
|---|------|-------------|
| 1 | Admin creates test flood alert | Manual alert via admin interface |
| 2 | Citizen views active alert | Alert displayed in Android app |
| 3 | Citizen asks question (voice) | "पानी बहुत तेजी से बढ़ रहा है, अब मैं क्या करूँ?" |
| 4 | System responds | Short, safe response in Hindi (text + speech) |
| 5 | Citizen asks follow-up | "मेरे साथ दो बच्चे हैं।" |
| 6 | System responds | Context-aware response |
| 7 | Offline mode demonstrated | Network disabled; cached alert visible |
| 8 | Pending message stored | Message queued, not claimed as delivered |

## 5. Demonstration Environment

- Backend running (local or staging).
- Android app installed on device.
- Manual test alert pre-configured.
- Synthetic data only.

## 6. What to Emphasize

- SachetSaarthi is complementary to official warning infrastructure.
- Official alerts remain independent of SachetSaarthi.
- No invented emergency information.
- Offline capability.
- Multilingual (Hindi, English, Maithili evaluated).
- Accessibility features.
- Safety validation.

## 7. What NOT to Claim

- C-DOT integration (unless authorized and implemented).
- SMS/IVR availability (unless authorized provider exists).
- Production-grade Maithili (unless tested with native speakers).
- Unimplemented features work.
- Performance benchmarks without test evidence.

## 8. Success Criteria

- Demonstration flows complete without errors.
- Responses are grounded and safe.
- Offline mode works.
- C-DOT integration readiness demonstrated (adapter design).

## 9. Related Documents

- [./CDOT_HANDOVER_PLAN.md](./CDOT_HANDOVER_PLAN.md) — Handover plan.
- [./INTEGRATION_CHECKLIST.md](./INTEGRATION_CHECKLIST.md) — Integration checklist.
- [../SYSTEM_ARCHITECTURE.md](#../../SYSTEM_ARCHITECTURE.md) — Architecture.
- [DEVELOPMENT_ROADMAP.md](../../DEVELOPMENT_ROADMAP.md) — Phase 12.
- [NON_NEGOTIABLE_RULES.md](../../NON_NEGOTIABLE_RULES.md) — Rules.
