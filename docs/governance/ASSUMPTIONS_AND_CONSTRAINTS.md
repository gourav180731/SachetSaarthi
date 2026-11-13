# Assumptions and Constraints — SachetSaarthi

## 1. Document Title

Assumptions and Constraints — SachetSaarthi

## 2. Purpose

This document records important assumptions and constraints for SachetSaarthi. These shape design and implementation decisions.

## 3. Assumptions

| # | Assumption | Impact if Wrong |
|---|------------|-----------------|
| A-01 | No authorized access to C-DOT/NDMA/SACHET during development | Manual alerts used; C-DOT adapter added later |
| A-02 | Java 25 LTS compatible with Spring Boot 4.x and Spring AI | Fallback to supported LTS version |
| A-03 | Android is the target mobile platform | iOS deferred |
| A-04 | PostgreSQL + PostGIS + pgvector available | Database choice would change |
| A-05 | Speech providers (BHASHINI/Android/other) support Hindi and English | Maithili may not be supported |
| A-06 | No SMS/IVR gateway authorized during development | SMS/IVR as FUTURE INTEGRATION only |
| A-07 | No existing frontend repository | React/TypeScript admin UI option |
| A-08 | Single region (India) initial focus | Multi-region deferred |

## 4. Constraints

| # | Constraint | Source |
|---|------------|--------|
| C-01 | Never replace official warning infrastructure | Rule 1 |
| C-02 | Official alert delivery independent of SachetSaarthi backend | Rule 2 |
| C-03 | Manual alerts temporary; not coupled to business logic | Rule 3 |
| C-04 | C-DOT integration adapter-based; no redesign | Rule 4 |
| C-05 | Never invent emergency information | Rule 5 |
| C-06 | Offline functionality mandatory | Rule 6 |
| C-07 | Privacy and security foundational; audio not retained by default | Rule 7 |
| C-08 | Java-first modular monolith; no unnecessary microservices | Architecture decision |
| C-09 | Version numbers centralized in DEPENDENCY_POLICY.md | Stack selection rule |
| C-10 | No hard-coded credentials or secrets | Security requirement |

## 5. Pending Institutional Dependencies

| Dependency | Why Pending | Required By |
|------------|-------------|-------------|
| C-DOT authorized access | No authorization during development | Phase 11 |
| C-DOT API specification | Not supplied | Phase 11 |
| NDMA/SACHET official access | No authorization during development | Future |
| SMS gateway authorization | No provider available | Phase 8 |
| IVR gateway authorization | No provider available | Phase 8 |
| Legal/institutional review | Required before production | Pre-production |

## 6. Related Documents

- [../SYSTEM_ARCHITECTURE.md](#../../SYSTEM_ARCHITECTURE.md) — Architecture constraints.
- [../architecture/ARCHITECTURE_DECISIONS.md](../architecture/ARCHITECTURE_DECISIONS.md) — Decisions log.
- [NON_NEGOTIABLE_RULES.md](../../NON_NEGOTIABLE_RULES.md) — Rules.
- [DEVELOPMENT_ROADMAP.md](../../DEVELOPMENT_ROADMAP.md) — Phase dependencies.
- [TECH_STACK.md](../../TECH_STACK.md) — Technology assumptions.
- [DEPENDENCY_POLICY.md](../../DEPENDENCY_POLICY.md) — Version assumptions.
- [RISKS_AND_MITIGATIONS.md](RISKS_AND_MITIGATIONS.md) — Risks.
- [OPEN_DECISIONS.md](OPEN_DECISIONS.md) — Open decisions.
