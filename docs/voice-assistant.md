# Regional Language Voice Assistant & Python Gateway

## 1. Overview & Voice Architecture

The Voice Assistant provides natural speech interaction for non-literate or distressed citizens across regional languages:
- **Hindi (`hi`):** Full conversational ASR, RAG, and TTS.
- **Maithili (`mai`):** Dedicated regional dialect support with experimental badge and fallback.
- **English (`en`):** Standard administrative and international support.

---

## 2. Python Voice Gateway Service

The Python FastAPI Voice Gateway (`voice-service/`) handles audio streaming:
- **VAD & Chunking:** Voice Activity Detection segments live speech.
- **ASR:** Speech-to-text inference with acoustic normalizer (`AudioNormalizer`).
- **Turn Interruption (Barge-In):** `TurnInterruptionDetector` cancels ongoing audio playback when the user begins speaking.
- **TTS Synthesis:** Piper / local audio synthesis sanitized by `TextSanitizerForSpeech`.

---

## 3. Integration with Spring Boot

The Python Voice Gateway does not generate autonomous emergency decisions. Upon transcribing speech:
1. It submits the transcript to Spring Boot `POST /api/v1/ai/ask` or `POST /api/v1/cases/distress`.
2. The Spring Boot backend applies the full `EmergencySafetyEngine` checks and RAG retrieval.
3. The verified text response is returned to the Python gateway for speech synthesis.
4. If the user utters life-threatening distress keywords (e.g. *"पानी घर में घुस गया है, हम छत पर फंसे हैं"*), the backend creates an immediate `CRITICAL` distress case.
