# API Design — SachetSaarthi

## 1. Document Title

API Design — SachetSaarthi

## 2. Purpose

This document defines the REST API design for SachetSaarthi's backend. APIs are provider-independent, versioned, secure, and documented via OpenAPI/Swagger.

## 3. API Design Principles

| Principle | Description |
|-----------|-------------|
| Provider-independent | No API contract tied to a specific AI/speech provider. |
| Versioned | URL versioning (/api/v1/...). |
| Secure | Authentication and authorization required. |
| Standard errors | Consistent error response format. |
| Paginated | List endpoints support pagination. |
| Idempotent | State-changing operations support idempotency. |
| Rate-limited | API abuse protection. |

## 4. Authentication

- All API endpoints require authentication (except public health/alert listing where appropriate).
- Spring Security manages authentication.
- Role-based access control (citizen, admin).
- API keys/tokens never exposed in URLs or logs.

## 5. Error Response Format

```json
{
  "timestamp": "2026-01-01T00:00:00Z",
  "status": 400,
  "error": "Bad Request",
  "message": "Human-readable error message",
  "path": "/api/v1/alerts",
  "requestId": "uuid"
}
```

## 6. Common Headers

| Header | Purpose |
|--------|---------|
| Authorization | Bearer token |
| Accept-Language | Citizen's preferred language |
| Idempotency-Key | Idempotency for state-changing requests |
| Content-Type | application/json |

## 7. Endpoint Groups

### 7.1 Alerts (Citizen)

| Method | Endpoint | Description | Auth |
|--------|----------|-------------|------|
| GET | /api/v1/alerts/active | List active alerts | Citizen |
| GET | /api/v1/alerts/{id} | Get alert detail | Citizen |
| GET | /api/v1/alerts/{id}/context | Get alert context for conversation | Citizen |

### 7.2 Alerts (Admin)

| Method | Endpoint | Description | Auth |
|--------|----------|-------------|------|
| POST | /api/v1/admin/alerts | Create manual alert | Admin |
| PUT | /api/v1/admin/alerts/{id} | Update alert | Admin |
| POST | /api/v1/admin/alerts/{id}/activate | Activate alert | Admin |
| POST | /api/v1/admin/alerts/{id}/cancel | Cancel alert | Admin |
| POST | /api/v1/admin/alerts/{id}/validate | Validate alert | Admin |
| POST | /api/v1/admin/alerts/upload-cap | Upload CAP XML | Admin |
| GET | /api/v1/admin/alerts/{id}/history | Get alert history | Admin |

### 7.3 Conversation

| Method | Endpoint | Description | Auth |
|--------|----------|-------------|------|
| POST | /api/v1/conversations | Create conversation | Citizen |
| POST | /api/v1/conversations/{id}/messages | Send message | Citizen |
| GET | /api/v1/conversations/{id}/messages | Get messages | Citizen |

### 7.4 Knowledge (Admin)

| Method | Endpoint | Description | Auth |
|--------|----------|-------------|------|
| POST | /api/v1/admin/knowledge | Ingest knowledge document | Admin |
| POST | /api/v1/admin/knowledge/{id}/approve | Approve document | Admin |
| GET | /api/v1/admin/knowledge | List knowledge documents | Admin |

### 7.5 Health and Monitoring

| Method | Endpoint | Description | Auth |
|--------|----------|-------------|------|
| GET | /actuator/health | Health status | Optional |
| GET | /actuator/info | Application info | Optional |

### 7.6 Offline Sync

| Method | Endpoint | Description | Auth |
|--------|----------|-------------|------|
| POST | /api/v1/sync/pending | Sync pending messages | Citizen |
| GET | /api/v1/sync/status | Sync status | Citizen |

## 8. Example Request/Response

### Send Conversation Message

**Request:**
```http
POST /api/v1/conversations/{id}/messages
Authorization: Bearer <token>
Accept-Language: hin
Idempotency-Key: <uuid>

{
  "content": "पानी बहुत तेजी से बढ़ रहा है, अब मैं क्या करूँ?",
  "is_voice": true,
  "language": "hin"
}
```

**Response:**
```json
{
  "id": "uuid",
  "conversationId": "uuid",
  "sender": "System",
  "content": "यह बाढ़ अलर्ट है। कृपया सुरक्षित स्थान पर जाएँ।",
  "language": "hin",
  "sentAt": "2026-01-01T00:00:00Z",
  "status": "Sent",
  "safetyValidated": true,
  "sourceAttribution": [
    {
      "source": "NDMA Flood Guidance",
      "version": "1.0"
    }
  ]
}
```

## 9. Pagination

List endpoints return:
```json
{
  "content": [...],
  "page": 0,
  "size": 20,
  "totalElements": 100,
  "totalPages": 5
}
```

## 10. Idempotency

State-changing POST/PUT endpoints support `Idempotency-Key` header. Same key = same result, no duplicate processing.

## 11. Rate Limiting

- Per-client rate limits configured via Spring Security / rate limiter.
- Limits defined per endpoint category (alert, conversation, admin).

## 12. API Versioning

- URL-based versioning: /api/v1/...
- Breaking changes require new version (v2).
- Deprecation policy documented before version removal.

## 13. OpenAPI / Swagger

- API documented with OpenAPI 3.x.
- Swagger UI available in non-production environments.
- Schema validates request/response bodies.

## 14. Related Documents

- [../SYSTEM_ARCHITECTURE.md](#../../SYSTEM_ARCHITECTURE.md) — Layer communication.
- [../architecture/MODULE_RESPONSIBILITIES.md](../architecture/MODULE_RESPONSIBILITIES.md) — Module interfaces.
- [./DATABASE_DESIGN.md](./DATABASE_DESIGN.md) — Entities exposed via API.
- [./DATA_DICTIONARY.md](./DATA_DICTIONARY.md) — Field definitions.
- [TECH_STACK.md](../../TECH_STACK.md) — REST, OpenAPI.
- [SECURITY.md](../security/SECURITY.md) — API security.
- [NON_NEGOTIABLE_RULES.md](../../NON_NEGOTIABLE_RULES.md) — No invented API contracts.
