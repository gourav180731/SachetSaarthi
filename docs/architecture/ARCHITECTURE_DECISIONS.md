# Architecture Decisions — SachetSaarthi

## 1. Document Title

Architecture Decisions — SachetSaarthi

## 2. Purpose

This document records significant architecture decisions, their rationale, alternatives considered, and status. It is the Architecture Decision Record (ADR) log for SachetSaarthi.

## 3. Decision Record

| ADR | Title | Status | Date | Summary |
|-----|-------|--------|------|---------|
| ADR-001 | Modular monolith architecture | PROPOSED | Documentation phase | Java-first modular monolith; no unnecessary microservices initially. |
| ADR-002 | Java 25 LTS + Spring Boot 4.x | PROPOSED | Documentation phase | Subject to compatibility verification. Fallback to supported LTS if incompatible. |
| ADR-003 | PostgreSQL + PostGIS + pgvector | PROPOSED | Documentation phase | Primary database with geographic and vector search capabilities. |
| ADR-004 | Redis only where justified | PROPOSED | Documentation phase | Not added by default; only for caching/rate limiting/temporary coordination. |
| ADR-005 | Adapter-based alert integration | PROPOSED | Documentation phase | ManualAlertAdapter, CapXmlAdapter, OfficialCdotAdapter (future), AuthorizedApiAdapter (future). |
| ADR-006 | Manual alerts as temporary dev input | PROPOSED | Documentation phase | ManualAlertAdapter is development-only; not coupled to business logic. |
| ADR-007 | Provider-independent AI/RAG | PROPOSED | Documentation phase | LLM and embedding providers abstracted behind interfaces; no single provider hard-coded. |
| ADR-008 | CAP 1.2 as initial format reference | PROPOSED | Documentation phase | Follows OASIS CAP 1.2; preserves distinction between original CAP data and internal normalized data. |
| ADR-009 | Android (Java) as initial mobile platform | PROPOSED | Documentation phase | Room, WorkManager, Retrofit/OkHttp, Android speech and accessibility APIs. |
| ADR-010 | Offline-first as first-class requirement | PROPOSED | Documentation phase | Local DB, encrypted storage, cached alerts/knowledge, pending queue, sync on reconnect. |
| ADR-011 | SMS/IVR as future provider adapters | PROPOSED | Documentation phase | Not assumed available; designed as provider adapters for future authorized integration. |
| ADR-012 | Root SYSTEM_ARCHITECTURE.md as canonical | PROPOSED | Documentation phase | docs/architecture/SYSTEM_ARCHITECTURE.md is a reference pointer. |
| ADR-013 | Spring Boot 4.1.2 (verified) | ACCEPTED | Milestone 1 | Verified current stable on spring.io; requires Java 17–27. |
| ADR-014 | Build on Java 22 (target Java 25) | ACCEPTED | Milestone 1 | Docs target Java 25; environment has Java 22. Spring Boot 4.1.2 supports 17–27. Build uses `-Dmaven.compiler.release=22`; default remains 25. |
| ADR-015 | Store alert geometry as GeoJSON text (PostGIS in Phase 7) | ACCEPTED | Milestone 1 | Keeps Milestone 1 verifiable without PostGIS; PostGIS spatial columns/indexes added in Phase 7. |
| ADR-016 | H2 profile for no-DB demos | ACCEPTED | Milestone 1 | Enables full HTTP demonstration without PostgreSQL/Docker; not for production. |
| ADR-017 | Placeholder admin API key (not full auth) | ACCEPTED (temporary) | Milestone 1 | Centralised filter so it can be replaced by full identity/RBAC in Phase 11 without touching controllers. |
| ADR-018 | `@EnableSpringDataWebSupport(VIA_DTO)` for paging | ACCEPTED | Milestone 1 | Stable JSON for `Page` responses; avoids unstable `PageImpl` serialization. |
| ADR-019 | Add `spring-boot-flyway` module (Spring Boot 4) | ACCEPTED | Milestone 2 | In Spring Boot 4, auto-config is split; `flyway-core` alone does not run migrations. Without this, Flyway silently never executed. |
| ADR-020 | Native PostGIS columns + JdbcTemplate (not Hibernate entity mapping) | ACCEPTED | Milestone 2 | Keeps H2 profile functional while giving PostgreSQL real spatial storage/queries behind a `GeoService` interface. |
| ADR-021 | Circle = centre Point + radius metres, not polygon | ACCEPTED | Milestone 2 | Matches CAP semantics; `ST_DWithin` on geography is metre-accurate. |
| ADR-022 | `ST_Covers` for polygon containment | ACCEPTED | Milestone 2 | Boundary points count as inside (documented). |
| ADR-023 | Allow DRAFT/VALIDATED → CANCELLED | ACCEPTED | Milestone 2 | Admins can discard drafts; ACTIVE → CANCELLED still primary path. |
| ADR-024 | Local PostgreSQL for integration tests (Testcontainers optional) | ACCEPTED | Milestone 2 | Docker daemon unavailable; real local PostgreSQL provides genuine verification. |

## 4. Decision Template

Future decisions should follow this template:

| Field | Description |
|-------|-------------|
| ADR ID | e.g., ADR-013 |
| Title | Short decision title |
| Status | PROPOSED / ACCEPTED / DEPRECATED / SUPERSEDED |
| Date | Decision date |
| Context | Situation requiring the decision |
| Decision | The decision made |
| Rationale | Why this decision was made |
| Alternatives Considered | Other options evaluated |
| Consequences | Positive and negative consequences |
| Related Documents | Documents affected |

## 5. Open Decisions

The following decisions are pending and recorded here:

| Decision | Why Pending | When to Resolve |
|----------|-------------|-----------------|
| Final Java version | Java 25 compatibility with Spring Boot 4.x and Spring AI not yet verified | Phase 1 start |
| Final Spring Boot version | Compatibility with Java 25 and Spring AI not yet verified | Phase 1 start |
| LLM provider selection | Provider-independent; to be selected in Phase 3/4 | Phase 3/4 |
| Embedding provider selection | To be selected in Phase 3 | Phase 3 |
| ASR provider (BHASHINI vs Android vs other) | Requires evaluation of Maithili support, licensing, privacy | Phase 6 |
| TTS provider | Same as ASR | Phase 6 |
| SMS provider adapter | No authorized provider available | Phase 8 |
| IVR provider adapter | No authorized provider available | Phase 8 |
| C-DOT adapter specification | No authorized access or specification supplied | Phase 11 |
| Web admin stack | To be selected after inspecting existing repository | Administration phase |

## 6. Related Documents

- [../SYSTEM_ARCHITECTURE.md](#../../SYSTEM_ARCHITECTURE.md) — Canonical architecture.
- [../TECH_STACK.md](../../TECH_STACK.md) — Technology stack.
- [../DEPENDENCY_POLICY.md](../../DEPENDENCY_POLICY.md) — Version policy.
- [../DEVELOPMENT_ROADMAP.md](../../DEVELOPMENT_ROADMAP.md) — Development roadmap.
