# SachetSaarthi — Security, Performance, Monitoring & Deployment Architecture (Milestone 14)

## 1. Security Architecture & Threat Mitigation

SachetSaarthi operates in life-critical emergency contexts where public trust, system availability, and data protection are paramount.

### 1.1 Non-Negotiable Privacy Invariant (Rule 7)
- **Zero Raw Voice Retention:** Audio streams sent to `/api/v1/voice/transcribe` or `/api/v1/voice/conversations/{id}/messages` are validated via magic bytes, transcribed in-memory, and immediately discarded. No audio recordings are persisted on disk or database.
- **Zero Citizen PII Retention:** No names, telephone numbers, Aadhaar numbers, or user accounts are required. Session tokens are ephemeral UUIDs.

### 1.2 Rate Limiting & DoS Shield
- `RateLimitingFilter`: Token bucket filter applied at the perimeter of `/api/v1/**`.
- Configured default: 60 requests/minute with burst capacity.
- Exceeded thresholds return `HTTP 429 Too Many Requests` with `Retry-After: 60`.
- Static PWA assets (`/index.html`, `/offline.html`, `/sw.js`, `/css/**`, `/js/**`) and health indicators (`/actuator/**`) are strictly exempt.

### 1.3 Security Headers
The system enforces standard HTTP security headers:
- `X-Content-Type-Options: nosniff`
- `X-Frame-Options: DENY`
- `X-XSS-Protection: 0`
- `Cache-Control: no-cache, no-store, max-age=0, must-revalidate` (for API endpoints)

---

## 2. Observability & Custom Actuator Health Indicators

Custom Spring Boot Actuator contributors provide deep component health inspection:
- `AiInferenceHealthIndicator`: Reports status and active model of Ollama / AI Provider.
- `VoiceEngineHealthIndicator`: Reports active status of Whisper ASR and Piper/Local TTS.
- `KnowledgeStoreHealthIndicator`: Reports total and approved document counts.

---

## 3. Production Container Deployment

### 3.1 Hardened Dockerfile
- Multi-stage build (Builder: Eclipse Temurin JDK 22; Final: Temurin JRE 22).
- Non-root user: `sachetuser` (UID 10001, GID 10001).
- Native container healthcheck via `/actuator/health`.
- Memory constraints: `-Xms512m -Xmx2048m -XX:+UseG1GC -XX:+ExitOnOutOfMemoryError`.

### 3.2 Docker Compose Topology
```mermaid
flowchart LR
    Client["Citizen / Admin Client"] -->|8080| App["sachetsaarthi-backend (Spring Boot 4.1.2)"]
    App -->|5432| DB["sachetsaarthi-db (PostgreSQL 16 + PostGIS 3.4)"]
    App -->|11434| Ollama["sachetsaarthi-ollama (Qwen 2.5 3B)"]
```
