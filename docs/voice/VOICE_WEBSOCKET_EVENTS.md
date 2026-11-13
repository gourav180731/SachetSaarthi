# SachetSaarthi Voice Gateway WebSocket Protocol Specification
**Document Version:** 1.0.0 | **Endpoint:** `ws://localhost:8000/ws/voice`

---

## 1. Protocol Overview

The `/ws/voice` endpoint provides full-duplex, low-latency audio streaming, continuous Voice Activity Detection (VAD), live transcription feedback, chunked speech synthesis streaming, and instantaneous barge-in cancellation.

All messages are UTF-8 JSON objects conforming to the general schema:
```json
{
  "type": "<event_type>",
  "data": { ... }
}
```

---

## 2. Client to Server Events

### `session.start`
Initiates a voice session linked to an existing Spring Boot conversation.
```json
{
  "type": "session.start",
  "data": {
    "conversation_id": "9d82ddf7-98b6-4cf1-bff7-76b50c3d53a1",
    "conversation_token": "3b43f46981b5c7d6759fc90e1029f7cafe5f206541fb03e065a9c8a2440b4604",
    "language": "hi",
    "review_mode": false
  }
}
```

### `audio.input`
Transmits a base64-encoded PCM audio slice (16 kHz, 16-bit mono or float32).
```json
{
  "type": "audio.input",
  "data": {
    "audio_base64": "UklGRi4AAABXQVZFZm10IBAAAAABAAEA..."
  }
}
```

### `turn.submit`
Explicitly finalizes a spoken or edited turn for processing by the Spring Boot Safety Engine.
```json
{
  "type": "turn.submit",
  "data": {
    "text": "दरभंगा में बाढ़ की क्या स्थिति है?",
    "audio_base64": ""
  }
}
```

### `session.interrupt`
**Barge-in Trigger:** Signals the server that the citizen interrupted assistant playback. Server immediately halts TTS generation, invalidates pending chunks for this turn, and resets to `LISTENING`.
```json
{
  "type": "session.interrupt",
  "data": {}
}
```

---

## 3. Server to Client Events

### `session.started`
Confirms session establishment and readiness for speech.
```json
{
  "type": "session.started",
  "session_id": "f83a2190-7d8b-4b16-86c2-0b1a03e1e912",
  "language": "hi",
  "state": "LISTENING"
}
```

### `speech.started`
Silero VAD detected human speech onset.
```json
{
  "type": "speech.started",
  "state": "SPEECH_DETECTED"
}
```

### `speech.stopped`
Silero VAD detected trailing silence ($\ge 800$ ms); speech buffer closed and sent to ASR.
```json
{
  "type": "speech.stopped",
  "state": "PROCESSING_AUDIO"
}
```

### `transcription.partial`
Interim recognized words emitted while user is speaking.
```json
{
  "type": "transcription.partial",
  "text": "बाढ़ आने पर"
}
```

### `transcription.final`
Complete utterance transcribed with confidence score.
```json
{
  "type": "transcription.final",
  "text": "बाढ़ आने पर क्या करें?",
  "language": "hi",
  "confidence": 0.94,
  "low_confidence": false
}
```

### `response.started`
Spring Boot guidance received; TTS chunk generation initiated.
```json
{
  "type": "response.started",
  "turn_sequence": 2,
  "state": "PROCESSING_TTS"
}
```

### `response.text`
Verified textual response and NDMA safety provenance citations.
```json
{
  "type": "response.text",
  "turn_sequence": 2,
  "answer": "बाढ़ आने पर तुरंत सुरक्षित व ऊंचे स्थान पर जाएं...",
  "language": "hi",
  "grounding_status": "GROUNDED",
  "sources": [
    {
      "documentTitle": "NDMA Standard Flood Advisory",
      "section": "Public Instructions"
    }
  ],
  "limitations": []
}
```

### `response.audio.chunk`
Synthesized speech audio segment (base64-encoded WAV). Emitted sequentially as sentences finish synthesizing.
```json
{
  "type": "response.audio.chunk",
  "turn_sequence": 2,
  "chunk_index": 0,
  "is_final": false,
  "audio_base64": "UklGRuQBAABXQVZFZm10IBAAAAABAAEA...",
  "state": "SPEAKING"
}
```

### `response.completed`
All audio chunks for this turn have been transmitted. Assistant ready for follow-up question.
```json
{
  "type": "response.completed",
  "turn_sequence": 2,
  "state": "WAITING_FOR_FOLLOWUP"
}
```

### `response.interrupted`
Confirms the active turn was invalidated and cancelled due to citizen barge-in.
```json
{
  "type": "response.interrupted",
  "turn_sequence": 2,
  "state": "INTERRUPTED"
}
```
