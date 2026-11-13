# API Documentation — SachetSaarthi Backend

## 1. Purpose

Reference for the implemented REST API (updated through Milestone 5). Authoritative runtime docs
are served by springdoc at `/swagger-ui.html` and `/api-docs`.

## 2. Base

- Base URL: `http://localhost:8080`
- Version prefix: `/api/v1`
- Content type: `application/json` (alert CAP ingestion also accepts `application/xml` and multipart)
- Admin endpoints require header `X-Admin-Api-Key: <key>` (development placeholder; Phase 11 replaces with full auth)

## 3. Error Format

```json
{
  "timestamp": "2026-11-03T06:32:05Z",
  "status": 400,
  "error": "Bad Request",
  "message": "latitude: Latitude out of range [-90, 90]: 91.0",
  "path": "/api/v1/alerts/nearby",
  "requestId": "uuid"
}
```

Status mapping: 400 validation, 404 not found / unmapped route, 409 data conflict (duplicate),
422 CAP/integration invalid, 500 unexpected (no internals leaked).

## 4. Endpoints

### 4.1 Health

| Method | Path | Auth | Description |
|--------|------|------|-------------|
| GET | `/api/v1/health` | Public | App health |
| GET | `/actuator/health` | Public | Actuator health |

### 4.2 Alerts (ingestion)

| Method | Path | Auth | Description |
|--------|------|------|-------------|
| POST | `/api/v1/alerts/manual` | Admin | Create manual alert |
| POST | `/api/v1/alerts/cap` | Admin | Ingest CAP 1.2 XML (raw body or multipart `file`) |

### 4.3 Alerts (retrieval & lifecycle)

| Method | Path | Auth | Description |
|--------|------|------|-------------|
| GET | `/api/v1/alerts` | Public (M2) | List alerts (`status`, `page`, `size`) |
| GET | `/api/v1/alerts/{alertId}` | Public (M2) | Get alert |
| GET | `/api/v1/alerts/{alertId}/history` | Public (M2) | Lifecycle history |
| PUT | `/api/v1/alerts/{alertId}` | Admin | Update alert |
| POST | `/api/v1/alerts/{alertId}/cancel` | Admin | Cancel alert (`reason` optional) |

### 4.4 Geographic matching

| Method | Path | Auth | Description |
|--------|------|------|-------------|
| GET | `/api/v1/alerts/nearby?latitude={lat}&longitude={lon}` | Public (M2) | Active alerts containing the point |
| POST | `/api/v1/alerts/geo/match` | Public (M2) | Same, JSON body |

`GeoMatchResponse`:
```json
{
  "latitude": 25.25,
  "longitude": 85.25,
  "spatialEnabled": true,
  "matchCount": 1,
  "matches": [
    {
      "alertId": "uuid",
      "event": "Flood",
      "headline": "Flood warning",
      "severity": "SEVERE",
      "urgency": "IMMEDIATE",
      "status": "ACTIVE",
      "effective": "2026-01-01T00:00:00Z",
      "expires": "2030-01-01T00:00:00Z",
      "matchType": "POLYGON"
    }
  ]
}
```

`spatialEnabled` is `false` on profiles without PostGIS (e.g. H2), so callers can distinguish
"no match" from "spatial disabled".

### 4.5 AI (RAG emergency question answering)

See [AI_API_DOCUMENTATION.md](./AI_API_DOCUMENTATION.md) for full request/response schemas, error handling, and language support.

| Method | Path | Auth | Description |
|--------|------|------|-------------|
| POST | `/api/v1/ai/ask` | Public (M4) | Ask emergency question with RAG context & citation provenance |
| GET | `/api/v1/ai/health` | Public (M4) | AI subsystem and LLM engine health check |
| GET | `/api/v1/ai/providers/status` | Public (M4) | Active LLM provider metadata and descriptor |

### 4.6 Conversation Engine (Multi-Turn Dialogue Sessions)

See [CONVERSATION_API_DOCUMENTATION.md](./CONVERSATION_API_DOCUMENTATION.md) for full request/response schemas, session lifecycle, and zero-knowledge ownership tokens.

| Method | Path | Auth Header | Description |
|--------|------|-------------|-------------|
| POST | `/api/v1/conversations` | Public (M5) | Start new conversation session |
| POST | `/api/v1/conversations/{id}/messages` | `X-Conversation-Token` (M5) | Send message & receive grounded contextual answer |
| GET | `/api/v1/conversations/{id}/messages` | `X-Conversation-Token` (M5) | Retrieve paginated message history |
| GET | `/api/v1/conversations/{id}` | `X-Conversation-Token` (M5) | Get conversation status and metadata |
| POST | `/api/v1/conversations/{id}/close` | `X-Conversation-Token` (M5) | Close conversation session |
| PATCH | `/api/v1/conversations/{id}/language` | `X-Conversation-Token` (M5) | Update preferred conversation language |
| DELETE | `/api/v1/conversations/{id}` | `X-Conversation-Token` (M5) | Delete conversation and message history |

### 4.7 Safety Engine

| Method | Path | Auth | Description |
|--------|------|------|-------------|
| POST | `/api/v1/safety/evaluate` | Public (M6) | Evaluate AI response against deterministic life-safety rules |

### 4.8 Voice Engine (ASR & TTS)

| Method | Path | Auth | Description |
|--------|------|------|-------------|
| POST | `/api/v1/voice/transcribe` | Public (M7) | Transcribe WAV/OGG audio into normalized text (zero voice retention) |
| POST | `/api/v1/voice/synthesize` | Public (M7) | Synthesize normalized emergency text into WAV audio |
| GET | `/api/v1/voice/languages` | Public (M7) | List supported voice languages and speech speed limits |

### 4.9 Accessibility & Simple Language

| Method | Path | Auth | Description |
|--------|------|------|-------------|
| POST | `/api/v1/accessibility/evaluate` | Public (M10) | Evaluate text for WCAG reading ease, sensory terms, and plain language |
| GET | `/api/v1/accessibility/standards` | Public (M10) | Retrieve WCAG 2.1 Level AA compliance parameters |

### 4.10 Offline Emergency Synchronization

| Method | Path | Auth | Description |
|--------|------|------|-------------|
| GET | `/api/v1/offline/manifest` | Public (M11) | Retrieve manifest of all available hazard packs with SHA-256 hashes |
| GET | `/api/v1/offline/packs/{packId}` | Public (M11) | Download specific versioned emergency pack rules |
| POST | `/api/v1/offline/verify` | Public (M11) | Client verification of local pack timestamp and staleness |

### 4.11 Citizen Notifications & Web Push

| Method | Path | Auth | Description |
|--------|------|------|-------------|
| GET | `/api/v1/notifications/active` | Public (M12) | Get unexpired active broadcast emergency notifications |
| POST | `/api/v1/notifications/subscribe` | Public (M12) | Register Web Push subscription endpoint |
| POST | `/api/v1/notifications/unsubscribe` | Public (M12) | Unregister Web Push subscription endpoint |
| POST | `/api/v1/notifications/broadcast` | Admin (M12) | Broadcast urgent notification across all push subscribers |

### 4.12 Admin Dashboard & Knowledge Governance

| Method | Path | Auth | Description |
|--------|------|------|-------------|
| GET | `/api/v1/admin/dashboard/metrics` | Admin (M13) | Aggregate real-time metrics (alerts, knowledge, subscribers, safety) |
| GET | `/api/v1/admin/safety/logs` | Admin (M13) | Retrieve anonymized zero-PII safety evaluation audit entries |
| GET | `/api/v1/admin/knowledge/pending` | Admin (M13) | List knowledge document versions pending review |
| POST | `/api/v1/admin/knowledge/{versionId}/approve` | Admin (M13) | Approve document version for RAG retrieval |
| POST | `/api/v1/admin/knowledge/{versionId}/reject` | Admin (M13) | Reject document version with feedback notes |

## 5. Examples

**Create manual alert:**
```bash
curl -X POST http://localhost:8080/api/v1/alerts/manual \
  -H "Content-Type: application/json" -H "X-Admin-Api-Key: dev-admin-key-change-me" \
  -d '{"identifier":"FLOOD-001","sender":"admin@example.gov.in","event":"Flood","urgency":"IMMEDIATE","severity":"SEVERE","certainty":"LIKELY","effectiveTime":"2026-01-01T00:00:00Z","expiryTime":"2030-01-01T00:00:00Z","headline":"Flood warning","description":"Flooding expected.","language":"en-IN","areas":[{"areaDescription":"Riverbank","polygon":[[85.0,25.0],[85.5,25.0],[85.5,25.5],[85.0,25.5]],"circle":{"latitude":25.25,"longitude":85.25,"radiusKm":10}}]}'
```

**Ingest CAP XML:**
```bash
curl -X POST http://localhost:8080/api/v1/alerts/cap \
  -H "Content-Type: application/xml" -H "X-Admin-Api-Key: dev-admin-key-change-me" \
  --data-binary @backend/samples/cap-flood-sample.xml
```

**Nearby:**
```bash
curl "http://localhost:8080/api/v1/alerts/nearby?latitude=25.25&longitude=85.25"
```

## 6. Coordinate Ordering

Public API takes **latitude then longitude**. GeoJSON follows **lon, lat** order. This is centralised
in `GeoJsonUtil` / `GeoCoordinateValidator` to avoid confusion.

## 7. Related Documents

- [CONVERSATION_API_DOCUMENTATION.md](./CONVERSATION_API_DOCUMENTATION.md)
- [CONVERSATION_ENGINE_ARCHITECTURE.md](./CONVERSATION_ENGINE_ARCHITECTURE.md)
- [AI_API_DOCUMENTATION.md](./AI_API_DOCUMENTATION.md)
- [LLM_PROVIDER_CONFIGURATION.md](./LLM_PROVIDER_CONFIGURATION.md)
- [docs/backend/API_DESIGN.md](./docs/backend/API_DESIGN.md)
- [MILESTONE_5_COMPLETION_REPORT.md](./MILESTONE_5_COMPLETION_REPORT.md)
