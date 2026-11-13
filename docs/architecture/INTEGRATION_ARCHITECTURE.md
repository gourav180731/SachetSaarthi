# Integration Architecture — SachetSaarthi

## 1. Document Title

Integration Architecture — SachetSaarthi

## 2. Purpose

This document defines how SachetSaarthi integrates with external systems, including alert sources, AI providers, speech providers, SMS/IVR gateways, and the future C-DOT integration. All integrations are adapter-based.

## 3. Integration Principles

1. **Adapter-based:** Every external system connects through a dedicated adapter implementing a common interface.
2. **No invented APIs:** Do not invent C-DOT, NDMA, SACHET, CAP official APIs, authentication methods, or endpoints.
3. **Normalized output:** All alert sources produce the same internal normalized alert representation.
4. **Future integration points marked:** C-DOT, SMS, IVR integrations are FUTURE INTEGRATION — not operational.
5. **Independence:** Official alert delivery never depends on SachetSaarthi integrations.

## 4. Alert Source Adapters

| Adapter | Source | Status | Implemented |
|---------|--------|--------|-------------|
| ManualAlertAdapter | Manually entered test alerts | Development | Phase 2 |
| CapXmlAdapter | CAP 1.2 XML file upload | Development | Phase 2 |
| OfficialCdotAdapter | C-DOT official source | FUTURE INTEGRATION | Not implemented |
| AuthorizedApiAdapter | Authorized API source | FUTURE INTEGRATION | Not implemented |

### Adapter Interface (Conceptual)

```java
public interface AlertAdapter {
    NormalizedAlert ingest(RawPayload payload) throws IntegrationException;
    boolean supports(SourceType sourceType);
    SourceVerification verifySource() throws IntegrationException;
}
```

**Key constraint:** Business logic depends on `AlertAdapter` interface and `NormalizedAlert`, not on any specific adapter implementation. This allows replacing ManualAlertAdapter with OfficialCdotAdapter without redesign.

## 5. AI Provider Integration

AI providers are abstracted behind provider-independent interfaces:

| Provider Type | Interface | Status |
|---------------|-----------|--------|
| LLM | LlmProvider | To be selected (Phase 3/4) |
| Embeddings | EmbeddingProvider | To be selected (Phase 3) |

**Rule:** No single provider hard-coded. Providers replaceable through interfaces.

## 6. Speech Provider Integration

| Provider | Status | Notes |
|----------|--------|-------|
| BHASHINI | Evaluate | Do not assume offline Maithili ASR/TTS |
| Android SpeechRecognizer | Evaluate | Where supported by device |
| Android TextToSpeech | Evaluate | Where supported by device |
| Other providers | Evaluate | Technically and legally suitable |

Speech providers abstracted behind `AsrProvider` and `TtsProvider` interfaces.

## 7. SMS and IVR Integration

| Integration | Status | Notes |
|-------------|--------|-------|
| SMS provider adapter | FUTURE INTEGRATION | No authorized provider available |
| IVR provider adapter | FUTURE INTEGRATION | No authorized provider available |

Designed as provider adapters. Do not assume SMS, IVR, or mobile operator integration is already available.

## 8. Future C-DOT Integration

When authorized access is available:
- Implement `OfficialCdotAdapter` against specifications supplied by C-DOT.
- No architectural redesign required.
- Do not invent C-DOT APIs, authentication, endpoints, or interface specifications.
- Document as pending institutional integration requirement.

## 9. Integration Security

- Adapter credentials managed through secret management (never hard-coded).
- Adapter inputs validated and sanitized.
- XML parsing secured against XXE.
- Audit logging of all integration events.
- Provider API keys never committed or logged.

## 10. Related Documents

- [../SYSTEM_ARCHITECTURE.md](#../../SYSTEM_ARCHITECTURE.md) — Canonical architecture.
- [../MODULE_RESPONSIBILITIES.md](./MODULE_RESPONSIBILITIES.md) — Module responsibilities.
- [ALERT_SOURCE_STRATEGY.md](../alerts/ALERT_SOURCE_STRATEGY.md) — Alert source strategy.
- [CAP_INTEGRATION.md](../alerts/CAP_INTEGRATION.md) — CAP integration details.
- [CDOT_FUTURE_INTEGRATION.md](../alerts/CDOT_FUTURE_INTEGRATION.md) — C-DOT future integration.
- [NON_NEGOTIABLE_RULES.md](../../NON_NEGOTIABLE_RULES.md) — Non-negotiable rules.
