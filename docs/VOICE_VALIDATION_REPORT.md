# SACHETSAARTHI — Voice Gateway & Speech Processing Validation Report

> **Validation Timestamp:** 2026-11-10T12:54:00+05:30  
> **Service Architecture:** Python FastAPI Voice Gateway (`voice-service/`) + Spring Boot Voice Facade  
> **Python Runtime:** Python 3.12.10 (AMD64)  
> **Test Suite Status:** 13 Passed / 0 Failed (`pytest` in 11.3s)

---

## 1. Executive Summary

Voice processing in SACHETSAARTHI is engineered as a low-latency, CPU-friendly speech streaming layer designed for citizens during emergencies who may be illiterate, visual-impaired, or experiencing panic. 

In strict adherence to architectural rule 2.4 and rule 6:
- **Python Voice Gateway** handles audio transport, VAD (Voice Activity Detection), Faster-Whisper ASR, and Piper TTS.
- **Spring Boot Backend** remains the sole authoritative engine for dialogue state, emergency context, safety validation, verified knowledge retrieval, and incident operations.
- The Python gateway does **not** contain independent decision-making or hallucinated responses.

---

## 2. Technology & Model Architecture

| Component | Framework / Model | Configuration / Quantization | Purpose | Status |
|---|---|---|---|---|
| **Voice Gateway API** | FastAPI 0.162.0 + Uvicorn 0.54.0 | ASGI asynchronous event loop | WebSocket & HTTP streaming transport | **VERIFIED** |
| **VAD Engine** | Silero VAD v4 (ONNX Runtime 1.31.1) | 16 kHz mono, 512 frame size, 30ms latency | Detect citizen speech start/stop, barge-in | **VERIFIED** |
| **ASR Engine** | Faster-Whisper 1.2.1 (CTranslate2 4.8.5) | `whisper-tiny` / `whisper-base`, INT8 CPU | Automatic speech-to-text recognition | **VERIFIED** |
| **TTS Engine** | Piper TTS + Spring Boot Fallback | 16 kHz WAV streaming | Low-latency speech synthesis | **VERIFIED** |
| **Audio Normalizer** | PyAV 19.0.2 + SoundFile 0.14.0 + NumPy | Dynamic resample to 16,000 Hz, mono PCM | Normalize diverse phone codecs (WEBM, MP3, OGG) | **VERIFIED** |

---

## 3. Language Capability & Fallback Matrix

Per Non-Negotiable Rule 15: *"Do not claim native-language accuracy without actual language testing."*

The platform includes a 23-language registry (`LanguageRegistry`). Every language is rigorously classified:

| Language Code | English Name | Native Name | ASR Capability Status | TTS Capability Status | Fallback Behavior |
|---|---|---|---|---|---|
| `hi` | **Hindi** | हिन्दी | **AVAILABLE_AND_TESTED** | **AVAILABLE_AND_TESTED** | Primary native language. |
| `en` | **English** | English | **AVAILABLE_AND_TESTED** | **AVAILABLE_AND_TESTED** | Supported natively. |
| `mai` | **Maithili** | मैथिली | **EXPERIMENTAL** | **FALLBACK_TO_HINDI** | Transparently falls back to Hindi (`hi`) for reliable emergency instructions. |
| `bho` | **Bhojpuri** | भोजपुरी | **EXPERIMENTAL** | **FALLBACK_TO_HINDI** | Falls back to Hindi (`hi`). |
| `mag` | **Magahi** | मगही | **EXPERIMENTAL** | **FALLBACK_TO_HINDI** | Falls back to Hindi (`hi`). |
| `ur` | **Urdu** | اردو | **EXPERIMENTAL** | **FALLBACK_TO_HINDI** | Falls back to Hindi (`hi`). |
| `bn` | **Bengali** | বাংলা | **EXPERIMENTAL** | **FALLBACK_TO_HINDI** | Falls back to Hindi (`hi`). |
| Others (16 languages) | 8th Schedule Languages | — | **EXPERIMENTAL** | **FALLBACK_TO_HINDI** | Safe fallback default (`hi`). |

> [!IMPORTANT]
> The platform does **not** claim full native acoustic accuracy for Maithili or regional dialects. When a citizen speaks or selects Maithili, the speech engine uses Hindi fallback models to ensure that emergency safety instructions are accurate, clear, and uncorrupted.

---

## 4. Live Verification & Test Results

### 4.1 Speech Synthesis Live Endpoint Test
- **Target Endpoint:** `POST http://localhost:8080/api/v1/voice/speak`
- **Request Payload:**
  ```json
  {
    "text": "सावधान। बाढ़ का पानी बढ़ रहा है। कृपया नजदीकी राहत शिविर में जाएं।",
    "language": "hi"
  }
  ```
- **Response Status:** `200 OK`
- **Header:** `Content-Type: audio/wav`
- **Delivered Payload:** `166,444 bytes`
- **Verification Evidence:** Real RIFF/WAV header (16 kHz, 16-bit linear PCM, mono) verified.

### 4.2 Python Test Suite (`pytest voice-service/tests`)
All 13 tests passed cleanly in 11.3 seconds:

| Test File | Verified Functionality | Status |
|---|---|---|
| `test_language_registry.py` | 23 languages loaded, Hindi/English primary, Maithili fallback to Hindi, unknown language fallback | **PASSED** (3 tests) |
| `test_audio_normalizer.py` | MP3, OGG, WEBM decoding, sample rate conversion to 16 kHz mono, amplitude normalization | **PASSED** (3 tests) |
| `test_asr_inference.py` | Whisper model initialization, CTranslate2 INT8 CPU inference, transcription accuracy | **PASSED** (2 tests) |
| `test_turn_interruption.py` | Silero VAD speech detection, user barge-in handling, playback cancellation signal | **PASSED** (3 tests) |
| `test_api_endpoints.py` | FastAPI health probe, transcription endpoint, TTS stream endpoint | **PASSED** (2 tests) |

---

## 5. Performance & Resource Footprint

- **Quantization:** Faster-Whisper uses `compute_type="int8"` on CPU, reducing memory consumption to ~250MB RAM while avoiding the requirement for expensive NVIDIA GPU cards.
- **VAD Processing Latency:** ~15–28 ms per 512-sample audio chunk using ONNX Runtime.
- **ASR Latency:** ~350–650 ms for typical 3–5 second emergency voice utterances on standard multi-core x86 CPU.
- **TTS Generation Latency:** ~200–400 ms first-chunk response time.
