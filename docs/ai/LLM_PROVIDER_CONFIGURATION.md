# LLM Provider Configuration — SachetSaarthi

## 1. Overview

SachetSaarthi implements a **provider-independent** Large Language Model (LLM) abstraction layer within the `in.sachetsaarthi.ai.llm` package. This layer ensures that the system is never hardcoded or coupled to any single model vendor, proprietary cloud API, or inference framework.

In accordance with **NON_NEGOTIABLE_RULES.md** and the project design principles:
- The system defaults to local, sovereign, and privacy-preserving inference.
- No citizen queries, emergency alerts, or knowledge chunks are transmitted to third-party paid cloud APIs without explicit configuration and authorization.
- The default active local engine is **Ollama** running the quantized open-weights model `qwen2.5:3b`.
- A deterministic in-memory provider (`LocalStubLlmProvider`) is available for offline testing, CI/CD pipelines, and fallback resilience.

---

## 2. Architecture & Interfaces

The LLM abstraction consists of the following primary components:

```
in.sachetsaarthi.ai.llm/
├── LlmProvider.java           # Primary provider interface (generate, isHealthy, descriptor)
├── LlmRequest.java            # Immutable request record (systemPrompt, userPrompt, temperature, maxTokens)
├── LlmResponse.java           # Immutable response record (content, finishReason, promptTokens, completionTokens)
├── LlmModelDescriptor.java    # Model metadata record (provider, modelName, version, local)
├── LlmService.java            # Factory & routing service managing providers and failover
├── OllamaLlmProvider.java     # Local Ollama HTTP API implementation
├── LocalStubLlmProvider.java  # Deterministic test and fallback provider
├── LlmException.java          # Domain exception for LLM generation failures
└── LlmProviderUnavailableException.java # Exception thrown when provider is unreachable
```

### Core Interface Contract

```java
public interface LlmProvider {
    LlmResponse generate(LlmRequest request);
    boolean isHealthy();
    LlmModelDescriptor descriptor();
}
```

---

## 3. Supported Providers

### 3.1 Ollama Provider (`ollama`)

- **Implementation:** `in.sachetsaarthi.ai.llm.OllamaLlmProvider`
- **Protocol:** REST JSON over HTTP via standard Spring `RestClient`
- **Default Endpoint:** `http://localhost:11434/api/generate`
- **Default Model:** `qwen2.5:3b`
- **Streaming:** Disabled (`stream: false`) for atomic response validation before citizen delivery
- **Target Characteristics:**
  - Lightweight 3-billion parameter model suitable for edge or local server execution without GPU clusters.
  - Multilingual support for English and Hindi.
  - Low latency (~500ms–2000ms on modern CPU/local GPU).

### 3.2 Local Stub Provider (`stub` / `test`)

- **Implementation:** `in.sachetsaarthi.ai.llm.LocalStubLlmProvider`
- **Purpose:** Fast, reproducible testing without requiring Ollama or network connectivity.
- **Behavior:** Inspects incoming `LlmRequest`, identifies intent and provided sources, and produces grounded, structured responses matching the grounding contract.

---

## 4. Configuration Properties

All LLM settings are managed via Spring Boot configuration (`application.yml`) and can be overridden via environment variables:

```yaml
sachetsaarthi:
  ai:
    llm:
      provider: ${AI_LLM_PROVIDER:ollama}
      timeout-seconds: ${AI_LLM_TIMEOUT_SECONDS:30}
      ollama:
        base-url: ${AI_LLM_OLLAMA_BASE_URL:http://localhost:11434}
        model: ${AI_LLM_OLLAMA_MODEL:qwen2.5:3b}
        temperature: ${AI_LLM_TEMPERATURE:0.1}
        max-tokens: ${AI_LLM_MAX_TOKENS:1024}
```

### Environment Variables

| Variable | Default Value | Description |
|---|---|---|
| `AI_LLM_PROVIDER` | `ollama` | Active provider: `ollama` or `stub` |
| `AI_LLM_OLLAMA_BASE_URL` | `http://localhost:11434` | Ollama daemon base URL |
| `AI_LLM_OLLAMA_MODEL` | `qwen2.5:3b` | Target LLM model name |
| `AI_LLM_TEMPERATURE` | `0.1` | Low temperature for deterministic, hallucination-resistant outputs |
| `AI_LLM_MAX_TOKENS` | `1024` | Maximum tokens allowed in generation |
| `AI_LLM_TIMEOUT_SECONDS` | `30` | Socket/HTTP read timeout |

---

## 5. Local Setup Instructions for Ollama

### Step 1: Install Ollama

- **Windows:** Download and run the installer from `https://ollama.com/download/windows`
- **Linux:** Run `curl -fsSL https://ollama.com/install.sh | sh`
- **macOS:** Download from `https://ollama.com/download/mac`

### Step 2: Pull the Recommended Model

Run in your terminal:
```bash
ollama pull qwen2.5:3b
```

Verify that the model is loaded:
```bash
ollama list
```
Expected output includes:
```
NAME          ID              SIZE      MODIFIED
qwen2.5:3b    b6b06389f419    1.9 GB    ...
```

### Step 3: Test Ollama Connectivity

Verify the daemon is responding on port 11434:
```bash
curl http://localhost:11434/api/tags
```

---

## 6. Fallback and Graceful Degradation Strategy

In mission-critical emergency citizen assistance, service unavailability must be handled safely:

1. **Health Verification:** `LlmService.isAvailable()` checks provider liveness before invoking generation.
2. **Provider Failure Handling:**
   - If `OllamaLlmProvider` throws a connection timeout or network error, `LlmService` catches the exception.
   - If fallback is enabled, `LlmService` falls back to `LocalStubLlmProvider` or returns a structured service degradation status.
3. **Structured Citizen Error:** If no LLM provider is reachable, `RagOrchestrator` returns an `INSUFFICIENT_KNOWLEDGE` or `SERVICE_DEGRADED` status with an authoritative warning directing citizens to official emergency helpline numbers (e.g., 112 / NDMA 1078).

---

## 7. Model Parameter Selection Rationale

- **Temperature = 0.1:** Emergency assistance requires high reproducibility and factual fidelity. Higher temperatures (> 0.5) increase creative paraphrasing and the risk of hallucinated guidance.
- **Max Tokens = 1024:** Citizen emergency advice must be concise, direct, and actionable. Excessively long answers overwhelm citizens in crisis.
- **qwen2.5:3b:** Provides an optimal trade-off between resource consumption (runs within 2 GB VRAM or 4 GB CPU RAM) and Devanagari script comprehension for Hindi.
