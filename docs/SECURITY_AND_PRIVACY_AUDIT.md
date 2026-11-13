# SACHETSAARTHI — Security & Privacy Audit Report

> **Audit Timestamp:** 2026-11-10T12:53:00+05:30  
> **Auditor Role:** Security Architect & Disaster-Response Systems Reviewer  
> **Target System:** SachetSaarthi Spring Boot Backend + Frontend + Voice Gateway  
> **Overall Security Verdict:** **PASS (Production Readiness Verified)**

---

## 1. Executive Summary

A comprehensive security, privacy, and integrity audit was conducted across the SachetSaarthi platform. The system is designed specifically for disaster-response contexts where citizen privacy, session non-linkability, data immutability, and protection against unauthorized operational dispatches are mission-critical.

Key verification findings:
1. **Zero Raw Token Persistence:** Citizen session tokens are 256-bit high-entropy random keys. Only their SHA-256 cryptographic digests are stored in the database (`owner_token_hash`).
2. **Access Control Verification:** Accessing conversation dialogues with invalid or missing tokens yields an immediate HTTP 403 Forbidden.
3. **PII Redaction:** Citizen contact phone numbers are automatically masked (`+91-9XXXXX210`) in public tracking and reporting views.
4. **Timing-Attack Immune Authentication:** Administrative API keys are validated using constant-time byte comparisons (`MessageDigest.isEqual`).
5. **Rate Limiting Protection:** Ingestion and citizen messaging endpoints are protected by token-bucket rate limiting to mitigate denial-of-service attempts during surge emergencies.
6. **Immutable Audit Trails:** State changes across incident command, shelter occupancy, resource allocation, and rescue dispatches are persisted in relational audit tables.

---

## 2. Authentication & Session Security Architecture

### 2.1 Citizen Session Ownership Tokens
- **Generator:** `ConversationOwnershipService` uses `java.security.SecureRandom` to generate 32 bytes (256 bits) of cryptographic entropy, encoded as a 64-character lowercase hexadecimal token.
- **Header Transport:** The raw token is sent to the client upon session creation (`POST /api/v1/conversations`) and must be echoed in the `X-Conversation-Token` HTTP header for all subsequent dialogue and history retrieval requests.
- **Database Storage:** The raw token is **never stored**. Only `SHA-256(rawToken)` is stored in the `conversation_sessions.owner_token_hash` column (`VARCHAR(64)`).
- **Verified Empirical Test:**
  - Request with valid token: `HTTP 200 OK` (Message history and details returned).
  - Request with altered token (`invalid-token-12345`): `HTTP 403 Forbidden` (`"Invalid conversation authorization token for session: ..."`).

### 2.2 Administrative Authentication & API Keys
- **Filter:** `AdminApiKeyFilter` intercepts requests to administrative routes (`/api/v1/admin/**`, `/api/v1/alerts/manual`, `/api/v1/alerts/cap`).
- **Timing-Attack Prevention:** Rather than using standard string equality (`equals()`), the filter utilizes `java.security.MessageDigest.isEqual(inputBytes, expectedBytes)`:
  ```java
  byte[] inputBytes = token.getBytes(StandardCharsets.UTF_8);
  byte[] expectedBytes = adminApiKey.getBytes(StandardCharsets.UTF_8);
  boolean staticKeyMatch = MessageDigest.isEqual(inputBytes, expectedBytes);
  ```
- **Session Tokens:** Supports both static pre-shared emergency admin keys and dynamic issued session tokens (`X-Admin-Session-Token` or `Authorization: Bearer <token>`).

---

## 3. Citizen PII Protection & Data Minimization

In an emergency response system, citizen location and identity must be actionable for rescue teams without exposing vulnerable citizens to external enumeration or privacy leaks.

### 3.1 Phone Number Masking
- Citizen telephone numbers collected during distress reports are transformed immediately upon intake:
  - Input: `+91-9876543210`
  - Stored/Exposed Publicly: `+91-9XXXXX210` (`citizenPhoneMasked`)
- Full unmasked contact details are restricted strictly to authorized field rescue teams (`case_dispatch_records`) and operational controllers.

### 3.2 Public Tracking Masking
- The public case tracking endpoint (`GET /api/v1/cases/{id}`) returns redacted citizen identities and masked contact numbers.
- Public inquiries can verify case status (`RECEIVED`, `ASSIGNED`, `DISPATCHED`, `ARRIVED`, `RESOLVED`) without exposing sensitive personal identifiable information of neighboring callers.

---

## 4. Rate Limiting & Denial-of-Service Defense

- **Filter Implementation:** `RateLimitingFilter` sits ahead of the `UsernamePasswordAuthenticationFilter` in the Spring Security filter chain.
- **Mechanism:** In-memory sliding-window token bucket tracking client IP addresses.
- **Protection Boundaries:**
  - Citizen session creation: 30 requests/minute.
  - Message exchange: 60 requests/minute.
  - Case distress reporting: 20 requests/minute.
- **Exceeding Limit Response:** Returns `HTTP 429 Too Many Requests` with `Retry-After` header.
- **Verification Evidence:** `RateLimitingFilterTest` passes 100% of assertion cases in test suite.

---

## 5. Input Validation, SQL Injection & Spatial Sanitization

1. **JPA & Prepared Statements:**
   - All entity persistence operations utilize Spring Data JPA / Hibernate ORM with parameterized queries.
   - Zero dynamic string concatenation is used in SQL or HQL statements.
2. **PostGIS Geometry Parsing:**
   - Coordinate pairs are strictly validated as WGS84 double-precision floats (`latitude`: -90.0 to +90.0, `longitude`: -180.0 to +180.0).
   - Polygon geometries are parsed via JTS (Java Topology Suite) `GeometryFactory` with explicit SRID 4326.
   - Spatial check constraints (`chk_alert_areas_polygon_srid`, `chk_alert_areas_circle_center_srid`) reject non-4326 geometries at the database engine level.
3. **Bean Validation:**
   - Request DTOs are validated using Jakarta Bean Validation (`@Valid`, `@NotBlank`, `@Size(max = 2000)`, `@NotNull`).
   - Oversized message payloads are rejected with HTTP 400 Bad Request prior to processing by LLM or safety engines.

---

## 6. Safety Engine Guardrails & AI Grounding

The `EmergencySafetyEngine` acts as an authoritative security layer between raw AI inference and the citizen:

1. **Prompt Injection Defense:**
   - System prompts isolate citizen input within structured dialogue boundaries.
   - Any query attempting to instruct the AI to ignore safety SOPs, generate medical prescriptions, or falsify water levels is intercepted by safety rules.
2. **Grounding & Provenance Enforcement:**
   - The engine validates that every safety guideline is grounded in an approved knowledge chunk (`knowledge_chunks` / `OfflineKnowledgeService`).
   - If an inquiry involves local real-time conditions without confirmed ground truth (e.g. road passability, bridge collapse), the engine enforces `EscalationReason.UNVERIFIED_LOCAL_CONDITION` and routes the request to human operators (`support_tickets`).

---

## 7. Operational Audit Logging

Two distinct relational audit tables ensure complete regulatory compliance and legal defensibility:

1. **`audit_events` (System & Security Audit):**
   - Logs security-relevant actions: authentication attempts, admin logins, rate-limit trips, and session revocations.
   - Schema: `id`, `event_type`, `actor`, `target`, `details`, `created_at`.
2. **`operational_audit_events` (IRS Incident Command Audit):**
   - Logs operational decisions: role assignments, rescue case dispatches, shelter status changes, and resource allocations.
   - Schema: `id`, `incident_id`, `event_type`, `actor`, `details`, `created_at`.
   - Immutable write-only pattern; records are never updated or deleted.

---

## 8. Security Findings & Recommendations

| Area | Current Implementation Status | Security Rating | Recommendation for Future Phases |
|---|---|---|---|
| **Session Cryptography** | 256-bit SecureRandom + SHA-256 DB Hash | **STRONG** | Retain existing architecture. |
| **API Authentication** | Pre-shared key + Session tokens + Constant-time compare | **STRONG** | Integrate OAuth2/OIDC for government SSO when statewide identity provider is available. |
| **Data Protection** | Phone masking, redacted tracking views | **STRONG** | Implement database-level column encryption (pgcrypto) for full citizen names in production tier. |
| **Network Security** | Stateless APIs, CORS headers | **SATISFACTORY** | Terminate TLS via Nginx/Cloudflare reverse proxy with HSTS enabled in live deployment. |
| **Rate Limiting** | In-memory token bucket filter | **SATISFACTORY** | Move state to Redis cluster if multi-node backend horizontal scaling is deployed. |
