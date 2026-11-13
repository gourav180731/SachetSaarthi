# Risks and Mitigations — SachetSaarthi

## 1. Document Title

Risks and Mitigations — SachetSaarthi

## 2. Purpose

This document identifies project risks and their mitigations.

## 3. Risk Register

| # | Risk | Likelihood | Impact | Mitigation |
|---|------|------------|--------|------------|
| R-01 | Java 25 / Spring Boot 4.x incompatibility | Medium | High | Verify compatibility in Phase 1; fallback to supported LTS |
| R-02 | No C-DOT authorized access | High | High | Manual alerts for dev; adapter-based design for later |
| R-03 | Maithili ASR/TTS not production-ready | High | Medium | Evaluate providers; native-speaker testing; don't claim until verified |
| R-04 | AI invents emergency information | Medium | Critical | Safety validation engine; verified RAG; no unsupported claims |
| R-05 | Offline functionality not reliable | Medium | High | Offline-first design from start; test offline modes |
| R-06 | No SMS/IVR provider | High | Medium | SMS/IVR as FUTURE INTEGRATION only; don't assume available |
| R-07 | Privacy breach (citizen data) | Low | Critical | Encryption, data minimization, retention policies, audit |
| R-08 | XXE via CAP XML | Low | Critical | XXE prevention; secure XML parsing |
| R-09 | Prompt injection overrides safety | Medium | Critical | Safety validation layer; untrusted input treatment |
| R-10 | Documentation drift/contradictions | Medium | Medium | Single source of truth; consistency audit; AGENTS.md enforcement |
| R-11 | No legal/institutional review | Medium | High | Document need for review; don't claim compliance |
| R-12 | Android device speech API variability | Medium | Medium | Evaluate per device; text fallback |

## 4. Risk Review

- Risks reviewed at each phase gate.
- New risks added as discovered.
- Mitigations verified before phase completion.

## 5. Related Documents

- [../SYSTEM_ARCHITECTURE.md](#../../SYSTEM_ARCHITECTURE.md) — Architecture.
- [../architecture/ARCHITECTURE_DECISIONS.md](../architecture/ARCHITECTURE_DECISIONS.md) — Decisions.
- [../architecture/FAILURE_AND_RECOVERY.md](../architecture/FAILURE_AND_RECOVERY.md) — Failure handling.
- [ASSUMPTIONS_AND_CONSTRAINTS.md](ASSUMPTIONS_AND_CONSTRAINTS.md) — Assumptions.
- [DEVELOPMENT_ROADMAP.md](../../DEVELOPMENT_ROADMAP.md) — Phase gates.
- [NON_NEGOTIABLE_RULES.md](../../NON_NEGOTIABLE_RULES.md) — Rules.
- [OPEN_DECISIONS.md](OPEN_DECISIONS.md) — Open decisions.
