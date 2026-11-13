# SachetSaarthi Voice Architecture & Pipeline Specification
**Document Version:** 1.0.0 | **Classification:** Official Emergency Architecture

---

## 1. System Overview

SachetSaarthi delivers a voice-first, real-time, multilingual emergency dialogue platform designed to provide rapid, factually grounded disaster advice to citizens in Indian regional languages (primarily Hindi, Maithili, and English, with extensibility across all 22 Eighth Schedule languages).

The architecture enforces strict separation of concerns:
- **Python Voice Gateway (Port 8000):** Real-time acoustic capture, Silero VAD turn-taking, INT8 CPU ASR (Faster-Whisper & IndicConformer), local procedural/neural TTS synthesis, audio chunk streaming, and acoustic/tactile barge-in interruption.
- **Spring Boot Core Backend (Port 8080):** **Sole authoritative domain engine** for emergency intelligence, official Common Alerting Protocol (CAP) 1.2 ingestion, PostGIS geospatial matching, NDMA standard operating procedure RAG retrieval, and the deterministic 8-rule `EmergencySafetyEngine`. The voice gateway **never** generates emergency advice independently.
- **React Frontend (Port 5173):** Accessible, responsive citizen interface providing real-time audio visualization (`AudioWaveform`), full-duplex WebSocket streaming, instant tactile barge-in, transcript verification/correction dialogs, and emergency hotline quick access.

```
+-----------------------------------------------------------------------------------+
|                           CITIZEN BROWSER CLIENT (5173)                           |
|  - Real-time AudioWaveform Visualizer                                             |
|  - Full-duplex WebSocket Audio Streaming (/ws/voice)                              |
|  - Instant Tactile & Acoustic Barge-in Interruption                               |
|  - Transcript Review & Correction Modal                                           |
+--------------------------+----------------------------------+---------------------+
                           |                                  ^
          PCM Audio Chunks |                                  | Synthesized WAV Audio
             (16 kHz Mono) |                                  | Chunks
                           v                                  |
+-----------------------------------------------------------------------------------+
|                        PYTHON VOICE GATEWAY (PORT 8000)                           |
|  +------------------------+  +--------------------------+  +--------------------+ |
|  |    Silero VAD ONNX     |  |   Faster-Whisper /       |  |  Local WAV /       | |
|  |   (512-sample frames)  |  |   IndicConformer ASR     |  |  Indic Parler TTS  | |
|  +------------------------+  +--------------------------+  +--------------------+ |
|  +------------------------+  +--------------------------+                         |
|  |  Turn Manager          |  |  Interruption Manager    |                         |
|  |  (17-State FSM)        |  |  (Turn Seq Tracking)     |                         |
|  +------------------------+  +--------------------------+                         |
+--------------------------+--------------------------------------------------------+
                           |
     POST /api/v1/conversations/{id}/messages
     Header: X-Conversation-Token: <token>
     Body: { message: "<transcript>", preferredLanguage: "hi" }
                           v
+-----------------------------------------------------------------------------------+
|                     SPRING BOOT BACKEND ENGINE (PORT 8080)                        |
|  - Zero-Knowledge Session Token Ownership (X-Conversation-Token)                  |
|  - Official CAP 1.2 Alert Ingestion & Lifecycle Management                        |
|  - PostGIS Geospatial Warning Area Intersection                                   |
|  - Approved NDMA Knowledge Document Retrieval (RAG)                               |
|  - Deterministic EmergencySafetyEngine (8 Strict Non-negotiable Rules)            |
|  - Local LLM Integration (Ollama qwen2.5:3b on Port 11434)                       |
+-----------------------------------------------------------------------------------+
```

---

## 2. Real-Time Turn-Taking & 17-State Machine

Turn-taking is managed by `app/core/turn_manager.py` implementing a 17-state finite state machine (FSM):

```
 [IDLE]
   | (session.start)
   v
 [CONNECTING] -> [LISTENING] <---------------------------------------------+
                   |                                                        |
                   | (VAD speech detected)                                  |
                   v                                                        |
                 [SPEECH_DETECTED]                                          |
                   |                                                        |
                   v                                                        |
                 [UTTERANCE_BUFFERING]                                      |
                   |                                                        |
                   | (Silence timeout: 800ms)                               |
                   v                                                        |
                 [PROCESSING_ASR]                                          |
                   |                                                        |
                   v                                                        |
                 [ASR_COMPLETE]                                             |
                   |                                                        |
                   +---> (Review mode enabled) -> [REVIEWING_TRANSCRIPT]    |
                   |                                       |                |
                   | <-------------------------------------+                |
                   v                                                        |
                 [DISPATCHING_SPRING_BOOT]                                  |
                   |                                                        |
                   v                                                        |
                 [AWAITING_SPRING_BOOT]                                     |
                   |                                                        |
                   v                                                        |
                 [SPRING_BOOT_RESPONDED]                                    |
                   |                                                        |
                   v                                                        |
                 [PROCESSING_TTS]                                          |
                   |                                                        |
                   v                                                        |
                 [STREAMING_AUDIO]                                          |
                   |                                                        |
                   v                                                        |
                 [SPEAKING] ------------------------------------------------+
                   |
                   | (Barge-in / Interruption)
                   v
                 [INTERRUPTED] ---> [LISTENING]
```

### State Definitions
1. **IDLE:** WebSocket client disconnected or waiting for session initialization.
2. **CONNECTING:** Handshake and token verification in progress.
3. **LISTENING:** Microphone open, Silero VAD monitoring 512-sample audio frames at 16 kHz.
4. **SPEECH_DETECTED:** VAD confidence exceeds 0.50 threshold for $\ge 3$ consecutive frames.
5. **UTTERANCE_BUFFERING:** Citizen speaking; PCM float32 samples accumulating in circular buffer.
6. **PROCESSING_ASR:** End of speech detected (silence $\ge 800$ ms); speech sent to INT8 ASR engine.
7. **ASR_COMPLETE:** Recognized text extracted with confidence score and language tag.
8. **REVIEWING_TRANSCRIPT:** Optional human-in-the-loop review allowing citizen to correct district names or numbers.
9. **DISPATCHING_SPRING_BOOT:** HTTP client preparing request to Spring Boot `/messages`.
10. **AWAITING_SPRING_BOOT:** Spring Boot querying PostGIS, NDMA RAG documents, and Ollama LLM.
11. **SPRING_BOOT_RESPONDED:** Response received and validated by `EmergencySafetyEngine`.
12. **PROCESSING_TTS:** Response sentence-chunked and synthesized via Local WAV / Parler.
13. **STREAMING_AUDIO:** Binary WAV chunks being transmitted over WebSocket.
14. **SPEAKING:** Frontend HTML5 / Web Audio API playing speech response.
15. **INTERRUPTED:** Citizen interrupted the assistant (tactile or acoustic barge-in). Active audio queue cleared.
16. **ERROR:** Graceful fallback triggered due to service degradation or network timeout.
17. **RECONNECTING:** Automatic reconnection attempt with backoff.

---

## 3. Acoustic & Tactile Barge-in (Interruption Logic)

When a citizen is in danger, they cannot wait for a long voice message to finish. SachetSaarthi implements zero-latency interruption:

1. **Acoustic Detection:** While in `SPEAKING` state, incoming audio frames are continuously analyzed by Silero VAD. When user speech energy exceeds threshold for 150 ms, an interruption event is raised.
2. **Tactile Interruption:** The frontend provides a prominent red "हस्तक्षेप करें / बोलें (Interrupt Assistant & Speak)" button. Clicking this triggers `voiceWs.interrupt()` immediately.
3. **Chunk Invalidation:**
   - Python `InterruptionManager` increments the active `turn_sequence`.
   - Any audio chunks generated for the prior `turn_sequence` are immediately dropped.
   - A `response.interrupted` event is emitted over WebSocket.
4. **Frontend Playback Halt:** The frontend `useAudioPlayer` immediately clears `chunkQueueRef`, cancels active `Audio` elements and `speechSynthesis`, resets the waveform visualizer, and resumes listening mode within 150 ms.

---

## 4. Latency Budget & CPU Resource Management

The system operates strictly within a host possessing **no dedicated GPU** (AMD Ryzen 7 CPU, 16 GB RAM).

| Pipeline Stage | Implementation | CPU Thread Count | Budget | Measured (Typical) |
|---|---|---|---|---|
| **VAD Frame Eval** | Silero VAD (ONNX Runtime INT8) | 2 | $< 25$ ms | 4.8 ms |
| **Silence Detection** | Trailing silence window | - | 800 ms | 800 ms |
| **ASR Transcription** | Faster-Whisper Base INT8 | 4 | $< 1500$ ms | 850 ms |
| **Safety RAG & Ollama** | Spring Boot + qwen2.5:3b (max 256 tokens) | 8 | $< 15000$ ms | 12000 ms |
| **TTS Chunk 1** | Local WAV Procedural Synthesizer | 2 | $< 200$ ms | 65 ms |
| **Time to First Audio (TTFA)** | From silence end to first spoken audio byte | - | $< 18$ s | ~13.5 s |
| **Barge-in Interruption** | VAD trigger to playback stop | 1 | $< 200$ ms | 80 ms |
