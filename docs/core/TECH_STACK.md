# Technology Stack — SachetSaarthi

## 1. Document Title

Technology Stack — SachetSaarthi

## 2. Purpose

This document defines the canonical technology stack for SachetSaarthi. It is the single source of truth for technology and version decisions. Version policy details are in DEPENDENCY_POLICY.md.

## 3. Architecture Style

Java-first, modular monolith. No unnecessary microservices during initial development. Logical modules are well-defined within the monolith (see MODULE_RESPONSIBILITIES.md).

## 4. Backend

| Category | Technology | Status / Notes |
|----------|------------|----------------|
| Language | Java 25 LTS | VERIFIED — Java 25 LTS exists. Environment has Java 22; upgrade required for exact match. |
| Framework | Spring Boot 4.1.2 | VERIFIED — current stable (2026). |
| Security | Spring Security | REQUIRED |
| Data Access | Spring Data JPA | REQUIRED |
| Validation | Spring Validation | REQUIRED |
| AI Integration | Spring AI | Where compatible with selected Spring Boot version |
| Build Tool | Maven | REQUIRED |
| API Style | REST APIs | REQUIRED |
| API Docs | OpenAPI / Swagger | REQUIRED |
| Migrations | Flyway | REQUIRED |

**Compatibility note:** If Java 25 or Spring Boot 4.x proves incompatible with the environment or dependencies, document the reason in DEPENDENCY_POLICY.md and select a supported LTS version. Do not silently downgrade or upgrade.

## 5. Database

| Category | Technology | Status / Notes |
|----------|------------|----------------|
| Primary DB | PostgreSQL | REQUIRED |
| Geographic | PostGIS | For geographic operations |
| Vector search | pgvector | For vector similarity search (RAG) |
| Cache / coordination | Redis | Only where justified (caching, rate limiting, temporary coordination). Do not add simply because commonly used. |

## 6. Android Application

| Category | Technology | Status / Notes |
|----------|------------|----------------|
| IDE | Android Studio | REQUIRED |
| Language | Java | Initial implementation preference |
| Local persistence | Room | REQUIRED |
| Background sync | WorkManager | REQUIRED |
| Networking | Retrofit or OkHttp | REQUIRED |
| Speech input | Android SpeechRecognizer | Where supported |
| Speech output | Android TextToSpeech | Where supported |
| Accessibility | Android accessibility APIs | REQUIRED |

**Device limitation note:** Evaluate device-specific offline limitations before making claims about offline ASR/TTS.

## 7. AI and RAG

| Category | Technology | Status / Notes |
|----------|------------|----------------|
| LLM integration | Provider-independent | Via interfaces; replaceable |
| Embeddings | Provider-independent abstraction | Via interfaces |
| Vector retrieval | pgvector (PostgreSQL) | Via Spring Data |
| Knowledge repository | Verified documents only | Source-attributed |
| Safety validation | Custom engine | REQUIRED |
| Prompt injection protection | Custom layer | REQUIRED |

AI providers must be replaceable through interfaces. Do not hard-code a single external model provider.

## 8. Speech

| Provider | Status | Notes |
|----------|--------|-------|
| BHASHINI APIs | Evaluate | Do not assume working offline Maithili ASR/TTS |
| Android native speech services | Evaluate | SpeechRecognizer / TextToSpeech where supported |
| Other providers | Evaluate | Must be technically and legally suitable |

Evaluate real model availability, dialect quality, licensing, privacy, and performance. Maithili support must not be assumed.

## 9. Administration Interface

| Category | Technology | Status / Notes |
|----------|------------|----------------|
| Web admin | React and TypeScript | Suitable option if no existing frontend exists |

Select a maintainable web administration stack after inspecting the existing repository.

## 10. Infrastructure and Testing

| Category | Technology | Status / Notes |
|----------|------------|----------------|
| Containerization | Docker | Evaluate |
| Local orchestration | Docker Compose | Evaluate |
| Unit testing | JUnit 5 | REQUIRED |
| Integration testing | Spring Boot Test | REQUIRED |
| DB testing | Testcontainers | Evaluate |
| Android testing | Android testing tools | Evaluate |
| Load testing | JMeter or equivalent | Evaluate |
| Security testing | OWASP practices | REQUIRED |
| CI/CD | Evaluate | |

## 11. Mandatory Stack Selection Rules

1. Verify versions from official documentation.
2. Check Java, Spring Boot, and Spring AI compatibility.
3. Select stable releases, not experimental versions.
4. Avoid unnecessary dependencies.
5. Explain why each major technology is selected.
6. Document alternatives where relevant.
7. Never introduce a new technology without explaining its architectural purpose.
8. Do not put version numbers in multiple documents independently; define a central version policy in DEPENDENCY_POLICY.md and reference it.

## 12. Version Policy Reference

All version numbers are centrally defined in [DEPENDENCY_POLICY.md](./DEPENDENCY_POLICY.md). This document references that file for versions; it does not duplicate them.

## 13. Related Documents

- [DEPENDENCY_POLICY.md](./DEPENDENCY_POLICY.md) — Central version and dependency policy.
- [MODULE_RESPONSIBILITIES.md](./docs/architecture/MODULE_RESPONSIBILITIES.md) — Module boundaries.
- [SYSTEM_ARCHITECTURE.md](./SYSTEM_ARCHITECTURE.md) — System architecture.
