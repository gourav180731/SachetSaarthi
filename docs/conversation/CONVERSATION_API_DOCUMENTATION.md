# Conversation API Documentation — SachetSaarthi

## 1. Overview

The Conversation Engine provides RESTful APIs for managing multi-turn emergency dialogue sessions. It allows citizens to have natural, ongoing conversations with SachetSaarthi while preserving emergency context, tracking household vulnerabilities (e.g., children, elderly), adapting to citizen corrections, and maintaining continuity with official alerts.

- **Base URL:** `http://localhost:8080/api/v1/conversations`
- **Default Content-Type:** `application/json`
- **Authorization Header:** `X-Conversation-Token: <token>` (required for all session-specific operations)
- **Backward Compatibility:** `POST /api/v1/ai/ask` continues to function for single-turn stateless queries.

---

## 2. Endpoints Summary

| Method | Path | Auth Header | Description |
|---|---|---|---|
| `POST` | `/api/v1/conversations` | None (Public) | Initialize a new conversation session |
| `POST` | `/api/v1/conversations/{id}/messages` | `X-Conversation-Token` | Send a message & receive a grounded contextual answer |
| `GET` | `/api/v1/conversations/{id}/messages` | `X-Conversation-Token` | Retrieve paginated message history (excludes internal system prompts) |
| `GET` | `/api/v1/conversations/{id}` | `X-Conversation-Token` | Retrieve conversation status and metadata |
| `POST` | `/api/v1/conversations/{id}/close` | `X-Conversation-Token` | Close an active conversation session |
| `PATCH` | `/api/v1/conversations/{id}/language` | `X-Conversation-Token` | Update preferred language for the conversation |
| `DELETE` | `/api/v1/conversations/{id}` | `X-Conversation-Token` | Permanently delete conversation and dialogue history |

---

## 3. Endpoint Specifications

### 3.1 Initialize Conversation (`POST /api/v1/conversations`)

Creates a new conversation session and generates an unguessable 256-bit cryptographic ownership token.

#### Request Body (`CreateConversationRequest`)
```json
{
  "preferredLanguage": "en",
  "alertId": "3fa85f64-5717-4562-b3fc-2c963f66afa6",
  "metadata": "Citizen located in Sector 7"
}
```

#### Response (`CreateConversationResponse` - HTTP 201 Created)
```json
{
  "conversationId": "7b8e1f2a-3c4d-4e5f-a6b7-8c9d0e1f2a3b",
  "sessionToken": "a3f5c7e9b1d2e4f6a8b0c2d4e6f8a0b2c4d6e8f0a2b4c6d8e0f2a4b6c8d0e2f4",
  "status": "ACTIVE",
  "preferredLanguage": "en",
  "linkedAlertId": "3fa85f64-5717-4562-b3fc-2c963f66afa6",
  "createdAt": "2026-11-03T10:00:00Z",
  "expiresAt": "2026-11-03T12:00:00Z"
}
```
> **Security Notice:** Store the `sessionToken` securely on the client. It is returned **only once** at creation. The server stores only its SHA-256 hash.

---

### 3.2 Send Message (`POST /api/v1/conversations/{id}/messages`)

Submits a citizen query in an active conversation. The system revalidates the linked alert, retrieves approved knowledge, incorporates past dialogue context and summaries, and generates a grounded response.

#### Headers
| Header | Value | Required |
|---|---|---|
| `X-Conversation-Token` | `<sessionToken>` | Yes |
| `Content-Type` | `application/json` | Yes |

#### Request Body (`SendMessageRequest`)
```json
{
  "message": "मेरे घर में 2 छोटे बच्चे हैं, हमें क्या करना चाहिए?",
  "preferredLanguage": "hi"
}
```

#### Response (`ConversationMessageResponse` - HTTP 200 OK)
```json
{
  "conversationId": "7b8e1f2a-3c4d-4e5f-a6b7-8c9d0e1f2a3b",
  "messageId": "9c1b2a3d-4e5f-6a7b-8c9d-0e1f2a3b4c5d",
  "sequenceNumber": 4,
  "answer": "बाढ़ के दौरान बच्चों को सुरक्षित और सूखे स्थान पर रखें। उन्हें केवल उबला हुआ पानी पिलाएं और आवश्यक दवाएं व पहचान पत्र साथ रखें।",
  "language": "hi",
  "intent": "CHILD_SAFETY",
  "groundingStatus": "ANSWERED",
  "alertContext": {
    "alertId": "3fa85f64-5717-4562-b3fc-2c963f66afa6",
    "status": "ACTIVE",
    "event": "Flood",
    "headline": "Severe River Inundation Warning",
    "effectiveTime": "2026-11-03T09:00:00Z",
    "expiryTime": "2026-11-03T15:00:00Z",
    "expired": false,
    "cancelled": false
  },
  "sources": [
    {
      "sourceId": "5e6f7a8b-9c0d-1e2f-3a4b-5c6d7e8f9a0b",
      "documentTitle": "NDMA Child Safety in Disasters",
      "versionId": "1a2b3c4d-5e6f-7a8b-9c0d-1e2f3a4b5c6d",
      "pageNumber": 3,
      "sectionHeading": "Drinking Water & Nutrition",
      "category": "knowledge_base",
      "approvalStatus": "APPROVED"
    }
  ],
  "limitations": [],
  "conversationStatus": "ACTIVE",
  "createdAt": "2026-11-03T10:02:30Z"
}
```

---

### 3.3 Retrieve Message History (`GET /api/v1/conversations/{id}/messages`)

Retrieves sequenced dialogue history for the conversation. Internal system prompts and boundary instructions are strictly omitted.

#### Query Parameters
- `page`: Page index (default: `0`)
- `size`: Page size (default: `20`)
- `sort`: Sort direction (default: `sequenceNumber,asc`)

#### Response (HTTP 200 OK)
```json
{
  "content": [
    {
      "messageId": "1a2b...",
      "role": "USER",
      "content": "There is flooding in my area. What is happening?",
      "language": "en",
      "intent": "FLOOD_GUIDANCE",
      "groundingStatus": null,
      "sequenceNumber": 1,
      "createdAt": "2026-11-03T10:00:15Z"
    },
    {
      "messageId": "2b3c...",
      "role": "ASSISTANT",
      "content": "An official flood warning is active for your area...",
      "language": "en",
      "intent": "FLOOD_GUIDANCE",
      "groundingStatus": "ANSWERED",
      "sequenceNumber": 2,
      "createdAt": "2026-11-03T10:00:20Z"
    }
  ],
  "totalElements": 2,
  "totalPages": 1
}
```

---

### 3.4 Get Conversation Details (`GET /api/v1/conversations/{id}`)

Returns metadata, activity timestamps, message count, and status.

#### Response (HTTP 200 OK)
```json
{
  "conversationId": "7b8e1f2a-3c4d-4e5f-a6b7-8c9d0e1f2a3b",
  "status": "ACTIVE",
  "preferredLanguage": "hi",
  "linkedAlertId": "3fa85f64-5717-4562-b3fc-2c963f66afa6",
  "messageCount": 4,
  "createdAt": "2026-11-03T10:00:00Z",
  "lastActivityAt": "2026-11-03T10:02:30Z",
  "expiresAt": "2026-11-03T12:02:30Z",
  "metadata": "Citizen located in Sector 7"
}
```

---

### 3.5 Close Conversation (`POST /api/v1/conversations/{id}/close`)

Closes the active conversation session. No further messages will be accepted.

#### Response (HTTP 200 OK)
```json
{
  "conversationId": "7b8e1f2a-3c4d-4e5f-a6b7-8c9d0e1f2a3b",
  "status": "CLOSED",
  ...
}
```

---

### 3.6 Update Language (`PATCH /api/v1/conversations/{id}/language`)

Updates the default language for subsequent turns.

#### Request Body
```json
{
  "preferredLanguage": "mai"
}
```

---

### 3.7 Delete Conversation (`DELETE /api/v1/conversations/{id}`)

Permanently deletes the session, dialogue history, and context summaries.
- **Response:** `204 No Content`

---

## 4. HTTP Error Handling & Status Codes

| HTTP Status | Error Type | Cause |
|---|---|---|
| `400 Bad Request` | Validation Error | Blank message, message length > 2000 characters, invalid request body. |
| `401 / 403 Forbidden` | Authorization Error | Missing or invalid `X-Conversation-Token`, or token belongs to another session. |
| `404 Not Found` | Not Found | Conversation ID does not exist. |
| `409 Conflict` | Session Conflict | Attempting to send a message to a `CLOSED` or `EXPIRED` session. |
