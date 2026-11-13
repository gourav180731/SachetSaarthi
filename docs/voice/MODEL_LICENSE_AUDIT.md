# SachetSaarthi Speech Model & Dependency License Audit
**Audit Date:** November 2026 | **Compliance Target:** 100% Permissive Open-Source & Self-Hosted

---

## 1. Core Models License Summary

| Component | Model Name | Source / Provider | License Type | Commercial Permissibility | Self-Hosted / Offline |
|---|---|---|---|---|---|
| **VAD** | Silero VAD v5 | `snakers4/silero-vad` (ONNX) | **MIT License** | Permitted | Fully Offline (2.32 MB local file) |
| **ASR** | Faster-Whisper Base | `Systran/faster-whisper` (CTranslate2) | **MIT License** | Permitted | Fully Offline INT8 quantized on CPU |
| **ASR (Indic)** | IndicConformer | AI4Bharat / CTranslate2 | **MIT License** | Permitted | Fully Offline CPU |
| **TTS (Local)** | Local WAV Procedural | SachetSaarthi Builtin | **Apache-2.0** | Permitted | 100% Offline Procedural Synthesizer |
| **TTS (Indic)** | IndicParler / Piper | HuggingFace / Rhasspy | **Apache-2.0 / MIT** | Permitted | Fully Offline CPU |
| **LLM Engine** | Qwen 2.5 3B Instruct | Alibaba Cloud / Ollama | **Apache-2.0** | Permitted | Fully Offline running via Ollama CPU |

---

## 2. Strict License Prohibitions Enforced

1. **Meta MMS (Massively Multilingual Speech):**
   - **Prohibition:** Meta MMS weights are distributed under `CC-BY-NC-4.0` (Creative Commons Non-Commercial 4.0).
   - **Enforcement:** Strictly prohibited from deployment in production or government agency workflows. SachetSaarthi does not bundle or depend on Meta MMS.
2. **Paid Cloud APIs:**
   - **Prohibition:** OpenAI Whisper API, ElevenLabs, Google Cloud Speech, Azure Cognitive Services.
   - **Enforcement:** Zero external API keys, zero cloud egress. Citizen audio packets never leave the local host or state emergency server boundary.

---

## 3. Python Gateway Core Dependencies Audit

| Package | Version | Declared License | Purpose |
|---|---|---|---|
| `fastapi` | 0.115.0+ | MIT | REST API & WebSocket routing |
| `uvicorn` | 0.30.0+ | BSD-3-Clause | ASGI server runner |
| `onnxruntime` | 1.19.0+ | MIT | Silero VAD CPU inference |
| `ctranslate2` | 4.4.0+ | MIT | Fast INT8 Whisper inference on CPU |
| `faster-whisper`| 1.0.0+ | MIT | High-performance Whisper wrapper |
| `soundfile` | 0.12.0+ | BSD-3-Clause | Audio I/O reading and writing |
| `scipy` | 1.14.0+ | BSD-3-Clause | Digital signal processing & resampling |
| `numpy` | 1.26.0+ | BSD-3-Clause | Numerical tensor operations |
| `httpx` | 0.27.0+ | BSD-3-Clause | Asynchronous HTTP client to Spring Boot |
| `pydantic` | 2.8.0+ | MIT | Schema validation and event parsing |
| `websockets` | 13.0+ | BSD-3-Clause | Real-time WebSocket connection handling |
