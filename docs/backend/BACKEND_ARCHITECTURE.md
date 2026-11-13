# Backend Architecture — SachetSaarthi

## 1. Document Title

Backend Architecture — SachetSaarthi

## 2. Purpose

This document defines the backend architecture for SachetSaarthi. Java-first, modular monolith using Spring Boot. No unnecessary microservices during initial development.

## 3. Architecture Style

Java-first, modular monolith. Logical modules are well-defined within the monolith (see MODULE_RESPONSIBILITIES.md). Modules communicate through defined interfaces, not as separate services.

## 4. Technology Stack (Backend)

| Component | Technology | Source |
|-----------|------------|--------|
| Language | Java 25 LTS | TECH_STACK.md / DEPENDENCY_POLICY.md |
| Framework | Spring Boot 4.x stable | TECH_STACK.md / DEPENDENCY_POLICY.md |
| Security | Spring Security | TECH_STACK.md |
| Data Access | Spring Data JPA | TECH_STACK.md |
| Validation | Spring Validation | TECH_STACK.md |
| AI | Spring AI (where compatible) | TECH_STACK.md |
| Build | Maven | TECH_STACK.md |
| API | REST + OpenAPI/Swagger | TECH_STACK.md |
| Migrations | Flyway | TECH_STACK.md |
| Database | PostgreSQL + PostGIS + pgvector | TECH_STACK.md |
| Cache | Redis (only if justified) | TECH_STACK.md |

## 5. Backend Module Mapping

| Layer | Modules |
|-------|---------|
| Layer 2 (Alert Integration) | alert, alert-integration, cap-parser |
| Layer 3 (Emergency Intelligence) | alert-context, conversation, intent, knowledge, rag, ai-provider, safety, gis, escalation |
| Layer 4A (Voice) | voice, language |
| Layer 4B (Accessibility) | accessibility |
| Layer 5 (Citizen/Admin) | administration |
| Cross-layer | identity, authorization, audit, monitoring |

## 6. Backend Diagram

```mermaid
graph TD
    Client[Android Client / Admin Web] --> API[REST API Gateway]
    API --> Security[Spring Security - AuthN/AuthZ]
    Security --> AlertMod[Alert Module]
    Security --> ConvMod[Conversation Module]
    Security --> IntentMod[Intent Module]
    Security --> RAGMod[RAG Module]
    Security --> SafetyMod[Safety Module]
    Security --> GISMod[GIS Module]
    Security --> EscalMod[Escalation Module]
    Security --> VoiceMod[Voice Module]
    Security --> AdminMod[Administration Module]
    
    AlertMod --> CapParser[CAP Parser]
    AlertMod --> DB[(PostgreSQL + PostGIS + pgvector)]
    ConvMod --> DB
    RAGMod --> VectorStore[(pgvector)]
    RAGMod --> Knowledge[Knowledge Repository]
    SafetyMod --> Knowledge
    GISMod --> DB
    VoiceMod --> ASR[ASR Provider]
    VoiceMod --> TTS[TTS Provider]
    AdminMod --> DB
    
    DB --> Flyway[Flyway Migrations]
    
    Audit[Audit Logging] -.-> AlertMod
    Audit -.-> ConvMod
    Audit -.-> AdminMod
    Audit -.-> DB
    
    Mon[Monitoring/Health] -.-> API
    
    style Security fill:#bbf,stroke:#333
    style SafetyMod fill:#ff9,stroke:#333
```

## 7. Security

- Spring Security for authentication and authorization.
- Role-based access control (admin, citizen).
- JWT or session-based authentication (PENDING DECISION).
- Password hashing (bcrypt/scrypt/argon2).
- API calls over HTTPS.
- Secrets never hard-coded.

## 8. Data Access

- Spring Data JPA with PostgreSQL.
- PostGIS for geographic operations.
- pgvector for vector similarity search.
- Flyway for database migrations.

## 9. API Design

- REST APIs.
- OpenAPI/Swagger documentation.
- Error response format standardized.
- Pagination for list endpoints.
- Idempotency for state-changing operations.
- API versioning (/api/v1/...).
- Rate limiting.

## 10. Offline Support

- Backend supports offline clients via cached data and sync API.
- Pending message synchronization.
- Alert version checks.

## 11. Related Documents

- [../SYSTEM_ARCHITECTURE.md](#../../SYSTEM_ARCHITECTURE.md) — Canonical architecture.
- [../architecture/MODULE_RESPONSIBILITIES.md](../architecture/MODULE_RESPONSIBILITIES.md) — Module responsibilities.
- [./DATABASE_DESIGN.md](./DATABASE_DESIGN.md) — Database design.
- [./DATA_DICTIONARY.md](./DATA_DICTIONARY.md) — Data dictionary.
- [./API_DESIGN.md](./API_DESIGN.md) — API design.
- [TECH_STACK.md](../../TECH_STACK.md) — Technology stack.
- [DEPENDENCY_POLICY.md](../../DEPENDENCY_POLICY.md) — Version policy.
- [SECURITY.md](../security/SECURITY.md) — Security.
