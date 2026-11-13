# SachetSaarthi Voice REST API Contract Specification
**Document Version:** 1.0.0 | **Protocols:** HTTP/1.1, JSON, WAV (audio/wav), WebM (audio/webm)

---

## 1. Gateway Health & Capability Introspection

### `GET /health`
Inspects operational status of the Voice Gateway and its connectivity to the Spring Boot authoritative backend.

**Response `200 OK`:**
```json
{
  "status": "UP",
  "service": "SachetSaarthi Voice Gateway",
  "version": "1.0.0",
  "spring_boot_connected": true,
  "vad_model": "Silero VAD (ONNX CPU)",
  "default_asr": "faster-whisper",
  "default_tts": "local-wav",
  "memory": {
    "total_gb": 16.44,
    "available_gb": 4.81,
    "percent_used": 70.8
  }
}
```

---

### `GET /languages`
Returns the status, script, BCP-47 identifier, and capability matrix for all 22 Eighth Schedule languages + English.

**Response `200 OK`:**
```json
{
  "total": 23,
  "languages": [
    {
      "id": "hi",
      "code_bcp47": "hi-IN",
      "english_name": "Hindi",
      "native_name": "हिन्दी",
      "script_code": "Deva",
      "asr_code": "hi",
      "tts_code": "hi-IN",
      "asr_status": "AVAILABLE_AND_TESTED",
      "tts_status": "AVAILABLE_AND_TESTED",
      "translation_status": "AVAILABLE_AND_TESTED",
      "emergency_vocab_status": "AVAILABLE_AND_TESTED",
      "native_speaker_reviewed": true,
      "fallback_language_id": "en"
    },
    {
      "id": "mai",
      "code_bcp47": "mai-IN",
      "english_name": "Maithili",
      "native_name": "मैथिली",
      "script_code": "Deva",
      "asr_code": "mai",
      "tts_code": "mai-IN",
      "asr_status": "EXPERIMENTAL",
      "tts_status": "EXPERIMENTAL",
      "translation_status": "EXPERIMENTAL",
      "emergency_vocab_status": "AVAILABLE_AND_TESTED",
      "native_speaker_reviewed": true,
      "fallback_language_id": "hi"
    }
  ]
}
```

---

## 2. Speech-to-Text (ASR)

### `POST /api/v1/voice/transcribe`
Ingests raw microphone audio, validates header integrity, converts to 16 kHz mono float32 PCM, and executes INT8 speech recognition.

**Headers:**
- `Content-Type: multipart/form-data`

**Form Parameters:**
| Field | Type | Required | Description |
|---|---|---|---|
| `file` | Binary | Yes | Audio file (WAV, WebM, OGG, or MP3) |
| `language` | String | No | BCP-47 or ISO-639-1 code hint (default: `hi`) |
| `provider` | String | No | `auto`, `faster-whisper`, or `indic-conformer` |

**Response `200 OK`:**
```json
{
  "text": "बाढ़ आने पर क्या करना चाहिए?",
  "language": "hi",
  "confidence": 0.942,
  "latency_ms": 782.4,
  "low_confidence": false,
  "provider": "indic-conformer"
}
```

**Errors:**
- `400 Bad Request`: Audio file exceeds maximum duration (60s) or has invalid headers.
- `422 Unprocessable Entity`: Audio data is entirely silent or corrupted.

---

## 3. Text-to-Speech (TTS)

### `POST /api/v1/voice/speak`
Synthesizes verified emergency instructions into playable WAV audio.

**Headers:**
- `Content-Type: application/json`

**Request Body:**
```json
{
  "text": "बाढ़ आने पर ऊंचे स्थान पर जाएं और बिजली के मुख्य स्विच को तुरंत बंद कर दें।",
  "language": "hi",
  "speed": 1.0
}
```

**Response `200 OK`:**
- `Content-Type: audio/wav`
- `Content-Disposition: inline; filename="response.wav"`
- `X-TTS-Duration-Ms: 3820`
- `X-TTS-Provider: local-wav`
- *Binary payload: Standard 16-bit 16 kHz linear PCM WAV byte stream.*

**Errors:**
- `400 Bad Request`: Text is empty or whitespace-only.

---

## 4. Spring Boot Authoritative Integration

### `POST /api/v1/conversations/{conversationId}/messages`
Dispatched by the Voice Gateway or Frontend to obtain verified emergency guidance from Spring Boot.

**Headers:**
- `Content-Type: application/json`
- `X-Conversation-Token: <session-ownership-token>`

**Request Body:**
```json
{
  "message": "बाढ़ आने पर क्या करें?",
  "preferredLanguage": "hi"
}
```

**Response `200 OK`:**
```json
{
  "conversationId": "9d82ddf7-98b6-4cf1-bff7-76b50c3d53a1",
  "messageId": "bb17840b-d3fb-4404-be82-b1970b7a19f5",
  "sequenceNumber": 2,
  "answer": "बाढ़ आने पर तुरंत सुरक्षित व ऊंचे स्थान पर जाएं...",
  "language": "hi",
  "intent": "FLOOD_GUIDANCE",
  "groundingStatus": "GROUNDED",
  "sources": [
    {
      "documentTitle": "NDMA Standard Operating Procedure for Floods",
      "section": "Public Advisory Section 4",
      "sourceType": "OFFICIAL_NDMA"
    }
  ],
  "limitations": []
}
```
