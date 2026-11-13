# Dependency Policy — SachetSaarthi

## 1. Document Title

Dependency Policy — SachetSaarthi

## 2. Purpose

This document is the central source of truth for dependency versions, selection criteria, and change control. All other documents reference this file for version numbers rather than defining them independently.

## 3. Central Version Definitions

The following table defines the canonical versions. These are targets subject to compatibility verification at the start of Phase 1.

| Component | Version | Status | Verification Source |
|-----------|---------|--------|---------------------|
| Java | 25 LTS | VERIFIED (docs) — ENVIRONMENT GAP | Official Java: Java 25 LTS exists. Environment has Java 22.0.2, not Java 25. Upgrade or build with Java 22 fallback. |
| Spring Boot | 4.1.2 | VERIFIED | Official Spring: Spring Boot 4.1.2 is current stable; requires Java 17+. |
| Spring AI | 2.0.2 | VERIFIED | Official Spring AI: 2.0.2 is current; compatible with Spring Boot 4.x. |
| Spring Security | Latest stable compatible | PENDING VERIFICATION | Official Spring documentation |
| Spring Data JPA | Part of Spring Boot | PENDING VERIFICATION | Official Spring documentation |
| Maven | Latest stable | PENDING VERIFICATION | Apache Maven |
| PostgreSQL | Latest stable | PENDING VERIFICATION | Official PostgreSQL documentation |
| PostGIS | Latest stable compatible with PostgreSQL | PENDING VERIFICATION | Official PostGIS documentation |
| pgvector | Latest stable | PENDING VERIFICATION | pgvector project |
| Redis | Only if justified | NOT ADDED BY DEFAULT | Redis documentation |
| Android SDK | Latest stable API level | PENDING VERIFICATION | Android developer documentation |
| Room | Latest stable | PENDING VERIFICATION | Android developer documentation |
| WorkManager | Latest stable | PENDING VERIFICATION | Android developer documentation |
| Retrofit / OkHttp | Latest stable | PENDING VERIFICATION | Square / official documentation |
| JUnit | 5.x | PENDING VERIFICATION | JUnit 5 documentation |
| Testcontainers | Latest stable | PENDING VERIFICATION | Testcontainers documentation |
| Flyway | Latest stable | PENDING VERIFICATION | Flyway documentation |
| Docker | Latest stable | EVALUATE | Docker documentation |
| React | Latest stable | EVALUATE | React documentation |
| TypeScript | Latest stable | EVALUATE | TypeScript documentation |

## 4. Version Selection Criteria

1. **Verify from official documentation.** Do not rely on blogs or third-party tutorials for version numbers.
2. **Check compatibility.** Java, Spring Boot, and Spring AI must be mutually compatible.
3. **Select stable releases.** No alpha, beta, or experimental versions for production dependencies.
4. **Avoid unnecessary dependencies.** Each dependency must have a documented architectural purpose.
5. **Explain selection rationale.** Every major technology selection must be justified.

## 5. Change Control

- Any change to a canonical version must be recorded here with reason, date, and compatibility check.
- No version number shall appear in multiple documents. If a version is referenced elsewhere, it must point to this document.
- Dependency additions require justification and approval.

## 6. Compatibility Verification Log

| Date | Component | Previous Version | New Version | Verified By | Notes |
|------|-----------|------------------|-------------|-------------|-------|
| — | — | — | — | — | No changes yet; documentation phase |

## 7. Related Documents

- [TECH_STACK.md](./TECH_STACK.md) — Technology stack referencing this policy.
- [SYSTEM_ARCHITECTURE.md](./SYSTEM_ARCHITECTURE.md) — Architecture depending on these technologies.
