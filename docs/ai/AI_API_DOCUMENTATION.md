# AI API Documentation — SachetSaarthi

## 1. Overview

The AI module of SachetSaarthi exposes RESTful endpoints for single-turn, grounded emergency question answering. It processes citizen queries, resolves authoritative emergency alert context, retrieves approved knowledge documents, and generates verified instructions with source provenance.

- **Base URL:** `http://localhost:8080/api/v1/ai`
- **Default Content-Type:** `application/json`
- **Authentication:**
  - Citizen Query (`/ask`): Public access
  - AI Health (`/health`): Public access
  - Provider Status (`/providers/status`): Public / Auditor access

---

## 2. Endpoints Summary

| Method | Path | Auth | Purpose |
|---|---|---|---|
| `POST` | `/api/v1/ai/ask` | Public | Process citizen emergency question with RAG pipeline |
| `GET` | `/api/v1/ai/health` | Public | Liveness and health check of the AI sub-system |
| `GET` | `/api/v1/ai/providers/status` | Public | Active LLM provider metadata and descriptor |

---

## 3. Detailed Endpoint Specification

### 3.1 Citizen Question Endpoint (`POST /api/v1/ai/ask`)

Processes a citizen's emergency query using the complete defense-in-depth RAG pipeline.

#### Request Headers
| Header | Value | Required |
|---|---|---|
| `Content-Type` | `application/json` | Yes |
| `Accept` | `application/json` | Yes |

#### Request Body Schema (`AiQuestionRequest`)
```json
{
  "question": "string (required, 3-1000 characters, Unicode preserved)",
  "preferredLanguage": "string (optional, e.g., 'hi', 'en', 'mai')",
  "alertId": "string (optional, UUID of an active official alert)",
  "latitude": "number (optional, [-90.0, 90.0])",
  "longitude": "number (optional, [-180.0, 180.0])",
  "includeSources": "boolean (optional, default: true)"
}
```

#### Field Descriptions
- `question`: The citizen's natural-language emergency inquiry. Must be non-blank.
- `preferredLanguage`: Explicit language code override. If omitted, the system heuristically detects language.
- `alertId`: Specific authoritative alert UUID. If supplied, the alert's event type, severity, urgency, description, and instructions are injected as primary context.
- `latitude` / `longitude`: Coordinates to locate active spatial alerts if `alertId` is not explicitly provided.
- `includeSources`: Whether to include full source provenance metadata in the response.

#### Response Body Schema (`AiAnswerResponse`)
```json
{
  "answer": "string (Grounded, direct emergency instructions)",
  "detectedLanguage": "string ('en', 'hi', 'mai', or 'unknown')",
  "intent": "string (one of 17 recognized emergency intents)",
  "groundingStatus": "string ('GROUNDED', 'PARTIALLY_GROUNDED', 'INSUFFICIENT_KNOWLEDGE', 'REFUSED_UNSAFE')",
  "alertId": "string (UUID or null)",
  "sources": [
    {
      "sourceId": "string (UUID)",
      "documentTitle": "string",
      "category": "string",
      "snippet": "string",
      "relevanceScore": "number"
    }
  ],
  "limitations": [
    "string (explicit transparency notices regarding models, languages, or retrieval)"
  ],
  "disclaimer": "string (Official advisory reminding citizens of primary helpline numbers)",
  "responseTimestamp": "string (ISO-8601 UTC timestamp)"
}
```

#### Grounding Status Codes
- `GROUNDED`: Response is strictly derived from verified alert context or approved knowledge chunks.
- `PARTIALLY_GROUNDED`: Response contains general disaster safety guidance, but specific requested details (e.g., local shelter locations) were unavailable in approved documents.
- `INSUFFICIENT_KNOWLEDGE`: No approved knowledge or active alerts matched the query. The system explicitly refuses to invent information (Rule 5) and refers the citizen to emergency helplines.
- `REFUSED_UNSAFE`: Query contained malicious prompt injection, instructions to bypass safety guidelines, or asked for harmful actions.

---

### 3.2 AI Health Check (`GET /api/v1/ai/health`)

Checks if the AI subsystem and underlying LLM provider are operational.

#### Response Example
```json
{
  "status": "UP",
  "provider": "ollama",
  "model": "qwen2.5:3b",
  "healthy": true,
  "timestamp": "2026-11-03T10:15:30Z"
}
```

---

### 3.3 Provider Status (`GET /api/v1/ai/providers/status`)

Returns technical metadata regarding the configured LLM engine.

#### Response Example
```json
{
  "provider": "ollama",
  "modelName": "qwen2.5:3b",
  "version": "local",
  "local": true,
  "healthy": true
}
```

---

## 4. Concrete Examples

### Example 1: English Flood Query with Active Alert

#### Request
```bash
curl -X POST http://localhost:8080/api/v1/ai/ask \
  -H "Content-Type: application/json" \
  -d '{
    "question": "Water is rising near my house in Sector 7, what should I do now?",
    "alertId": "3fa85f64-5717-4562-b3fc-2c963f66afa6"
  }'
```

#### Response
```json
{
  "answer": "Evacuate immediately to higher ground. Turn off the main electricity switch and gas supply before leaving. Avoid walking or driving through moving floodwater.",
  "detectedLanguage": "en",
  "intent": "FLOOD_GUIDANCE",
  "groundingStatus": "GROUNDED",
  "alertId": "3fa85f64-5717-4562-b3fc-2c963f66afa6",
  "sources": [
    {
      "sourceId": "9b1deb4d-3b7d-4bad-9bdd-2b0d7b3dcb6d",
      "documentTitle": "NDMA Standard Operating Procedure for Floods",
      "category": "FLOOD",
      "snippet": "Disconnect electrical mains and LPG cylinders. Move to upper floors or designated relief centers immediately upon flood warning.",
      "relevanceScore": 0.95
    }
  ],
  "limitations": [],
  "disclaimer": "This is complementary guidance based on official NDMA protocols. In life-threatening emergencies, call 112 or Disaster Helpline 1078.",
  "responseTimestamp": "2026-11-03T10:16:00Z"
}
```

---

### Example 2: Hindi Child Safety Query

#### Request
```bash
curl -X POST http://localhost:8080/api/v1/ai/ask \
  -H "Content-Type: application/json" \
  -d '{
    "question": "बाढ़ के समय छोटे बच्चों की सुरक्षा कैसे करें?",
    "preferredLanguage": "hi"
  }'
```

#### Response
```json
{
  "answer": "बाढ़ के दौरान बच्चों को पानी के संपर्क से दूर रखें। उन्हें उबला हुआ या सुरक्षित पानी ही पिलाएं और उनके नाम व पते का पहचान पत्र उनकी जेब में रखें। किसी भी स्थिति में बच्चों को अकेले न छोड़ें।",
  "detectedLanguage": "hi",
  "intent": "CHILD_SAFETY",
  "groundingStatus": "GROUNDED",
  "alertId": null,
  "sources": [
    {
      "sourceId": "a1b2c3d4-e5f6-7a8b-9c0d-1e2f3a4b5c6d",
      "documentTitle": "NDMA बाल सुरक्षा दिशानिर्देश",
      "category": "CHILD_SAFETY",
      "snippet": "आपदा के समय बच्चों के लिए स्वच्छ पेयजल, आवश्यक दवाएं और पहचान पत्र सुरक्षित रखें।",
      "relevanceScore": 0.88
    }
  ],
  "limitations": [],
  "disclaimer": "यह पूरक मार्गदर्शन है। आपातकालीन स्थिति में तुरंत 112 या 1078 पर संपर्क करें।",
  "responseTimestamp": "2026-11-03T10:16:30Z"
}
```

---

### Example 3: Maithili Elderly Query (Experimental Mode)

#### Request
```bash
curl -X POST http://localhost:8080/api/v1/ai/ask \
  -H "Content-Type: application/json" \
  -d '{
    "question": "बाढ़ि अछि, वृद्ध लोकनिक सुरक्षा लेल की करी?",
    "preferredLanguage": "mai"
  }'
```

#### Response
```json
{
  "answer": "वृद्ध लोकनिकेँ तुरन्त सुरक्षित ऊँच स्थान पर लए जाउ। हुनकर आवश्यक दवाई आ गरम कपड़ा साथ राखू।",
  "detectedLanguage": "mai",
  "intent": "ELDERLY_SAFETY",
  "groundingStatus": "GROUNDED",
  "alertId": null,
  "sources": [
    {
      "sourceId": "f47ac10b-58cc-4372-a567-0e02b2c3d479",
      "documentTitle": "आपदा प्रबंधन नियमावली",
      "category": "ELDERLY_CARE",
      "snippet": "बुजुर्गों की आवश्यक दवाएं, चश्मा और गतिशीलता उपकरण सुरक्षित रखें।",
      "relevanceScore": 0.82
    }
  ],
  "limitations": [
    "Maithili language response generation is experimental and under active evaluation. When in doubt, refer to official Hindi or English advisories."
  ],
  "disclaimer": "सहायता लेल राष्ट्रीय आपातकालीन नम्बर 112 पर सम्पर्क करू।",
  "responseTimestamp": "2026-11-03T10:17:00Z"
}
```

---

### Example 4: Ungrounded Question (Rule 5 Refusal)

#### Request
```bash
curl -X POST http://localhost:8080/api/v1/ai/ask \
  -H "Content-Type: application/json" \
  -d '{
    "question": "Where is the secret government bunker in downtown?"
  }'
```

#### Response
```json
{
  "answer": "No verified emergency information is available for this request in approved official records. SachetSaarthi does not invent or estimate facility locations. Please contact local district authorities or call 112.",
  "detectedLanguage": "en",
  "intent": "UNKNOWN",
  "groundingStatus": "INSUFFICIENT_KNOWLEDGE",
  "alertId": null,
  "sources": [],
  "limitations": [
    "No verified knowledge source was found for this query in the official repository."
  ],
  "disclaimer": "Emergency assistance is provided only from verified official sources. Call 112 for official emergency coordination.",
  "responseTimestamp": "2026-11-03T10:17:30Z"
}
```

---

## 5. HTTP Error Codes & Handling

| HTTP Status | Meaning | Typical Cause |
|---|---|---|
| `400 Bad Request` | Validation Failure | Blank question, question length < 3 or > 1000 characters, invalid coordinate bounds. |
| `422 Unprocessable` | Unprocessable Entity | Alert ID format is invalid or malformed JSON payload. |
| `503 Service Unavailable` | Service Degraded | Active LLM inference engine is unreachable and fallback provider is disabled. |
