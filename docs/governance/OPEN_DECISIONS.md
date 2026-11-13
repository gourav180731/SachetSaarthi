# Open Decisions — SachetSaarthi

## 1. Document Title

Open Decisions — SachetSaarthi

## 2. Purpose

This document records decisions that are pending and need to be resolved during development.

## 3. Open Decisions

| # | Decision | Why Pending | When to Resolve |
|---|----------|-------------|-----------------|
| OD-01 | Final Java version | Java 25 compatibility with Spring Boot 4.x and Spring AI not yet verified | Phase 1 start |
| OD-02 | Final Spring Boot version | Compatibility with Java 25 and Spring AI not yet verified | Phase 1 start |
| OD-03 | Android min/target SDK | Not yet determined | Phase 1/5 |
| OD-04 | LLM provider selection | Provider-independent; to be evaluated | Phase 3/4 |
| OD-05 | Embedding provider selection | To be evaluated | Phase 3 |
| OD-06 | ASR provider (BHASHINI/Android/other) | Requires Maithili support, licensing, privacy evaluation | Phase 6 |
| OD-07 | TTS provider | Same as ASR | Phase 6 |
| OD-08 | Authentication method (JWT/session) | Not yet determined | Phase 1 |
| OD-09 | MFA for admin | Not yet determined | Phase 1 |
| OD-10 | SMS provider authorization | No authorized provider available | Phase 8 |
| OD-11 | IVR provider authorization | No authorized provider available | Phase 8 |
| OD-12 | C-DOT API specification | Not supplied by C-DOT | Phase 11 |
| OD-13 | Web admin stack | To be selected after inspecting existing repository | Administration phase |
| OD-14 | Conversation data retention period | Not yet determined | Phase 4/5 |
| OD-15 | Legal/institutional review requirements | Not yet determined | Pre-production |

## 4. Decision Process

When resolving an open decision:
1. Record the decision in ARCHITECTURE_DECISIONS.md.
2. Update any documents affected by the decision.
3. Move the decision from this file to the decisions log.
4. Update version references in DEPENDENCY_POLICY.md if applicable.

## 5. Related Documents

- [../architecture/ARCHITECTURE_DECISIONS.md](../architecture/ARCHITECTURE_DECISIONS.md) — Decisions log.
- [../SYSTEM_ARCHITECTURE.md](#../../SYSTEM_ARCHITECTURE.md) — Architecture.
- [DEPENDENCY_POLICY.md](../../DEPENDENCY_POLICY.md) — Version policy.
- [TECH_STACK.md](../../TECH_STACK.md) — Technology stack.
- [DEVELOPMENT_ROADMAP.md](../../DEVELOPMENT_ROADMAP.md) — Phase dependencies.
