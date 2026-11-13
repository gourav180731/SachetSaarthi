# Voice Engine Architecture — SachetSaarthi
## Speech-to-Text (ASR) & Text-to-Speech (TTS)

---

### 1. Document Title & Purpose
This document details the voice-first architecture for SachetSaarthi (`in.sachetsaarthi.voice.*`), enabling citizens to speak naturally and receive safe, understandable spoken emergency guidance during critical disaster events.

---

### 2. Architecture Overview

```mermaid
flowchart TD
    CitizenAudio[Citizen Spoken Audio\nWAV, MP3, OGG, WEBM, M4A, FLAC] --> AudioVal[AudioValidationService\nFormat, Size, Magic Bytes Check]
    AudioVal --> ASR[SpeechRecognitionService\nLocal Faster-Whisper / Fallback]
    ASR --> Transcript[Transcription & Language Detection\nDevanagari Preservation]
    Transcript --> ConvEngine[ConversationEngine & RAG\nMulti-turn Dialogue Context]
    ConvEngine --> SafetyEngine[EmergencySafetyEngine\n17 Disaster Categories & Safety Rules]
    SafetyEngine --> TextResp[Validated Grounded Text Response]
    TextResp --> Sanitizer[TextSanitizerForSpeech\nStrip Citations, URLs, System Markers]
    Sanitizer --> TTS[TextToSpeechService\nLocal PCM WAV / Piper TTS]
    TTS --> AudioResp[Citizen Audio Playback\n16kHz 16-bit PCM Audio Stream]
```

---

### 3. Speech-to-Text (ASR) Layer
1. **Abstraction SPI (`AsrProvider`):** Decouples the speech recognition engine from vendor-specific libraries.
2. **Provider Implementations:**
   - `WhisperHttpAsrProvider`: Connects to self-hosted, local Faster-Whisper, Whisper.cpp, or OpenAI-compatible local ASR daemon (`http://localhost:8000/v1/audio/transcriptions`).
   - `LocalFallbackAsrProvider`: Deterministic local provider guaranteeing offline operational readiness and test reliability.
3. **Audio Validation (`AudioValidationService`):**
   - Validates file sizes (max 25MB configurable), formats, and inspects magic byte headers (`RIFF` for WAV, `ID3`/sync for MP3, `OggS` for OGG, `fLaC` for FLAC, `EBML` for WEBM). Rejects disguised non-audio files or scripts.
4. **Devanagari Preservation:** Maintains native Hindi and Maithili script integrity across transcription.

---

### 4. Text-to-Speech (TTS) Layer
1. **Critical Safety Invariant (`TextSanitizerForSpeech`):**
   - Internal knowledge source citations (`[src:...]`) and technical metadata must NEVER be read aloud to citizens in distress.
   - Cleans markdown formatting, hashes, asterisks, URLs, and boundary lines.
   - Normalizes whitespace and punctuation spacing before synthesis.
2. **Controlled Segmentation:**
   - Automatically segments long emergency guidance across natural sentence boundaries (Hindi danda `।`, English `.`, `!`, `?`) to support streaming playback and low-latency audio delivery.
3. **Provider Implementations (`TtsProvider`):**
   - `PiperHttpTtsProvider`: Integrates with self-hosted Piper TTS servers.
   - `LocalWavTtsProvider`: Built-in offline synthesizer generating valid 16kHz 16-bit mono PCM RIFF WAV audio without external service dependencies.

---

### 5. Voice REST APIs
- `POST /api/v1/voice/transcribe`: Accepts multipart audio, returns transcription, detected language, confidence, and latency.
- `POST /api/v1/voice/speak`: Accepts text, language, speed; returns direct `audio/wav` binary stream.
- `POST /api/v1/voice/conversations/{conversationId}/messages`: Executes full voice turn: accepts audio input, validates ownership token, runs dialogue & safety validation, and returns both text and base64 playable audio.

---

### 6. Voice Privacy & Security (Rule 7)
- Raw voice recordings are processed in-memory and are NOT retained on disk by default.
- Zero audio waveforms or citizen voice bytes are recorded in audit or application logs.
- Permitted in `SecurityConfig` without leaking citizen PII.
