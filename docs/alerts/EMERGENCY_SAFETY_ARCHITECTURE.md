# Emergency Safety & Decision Validation Engine Architecture — SachetSaarthi

## 1. Document Title & Purpose
This document details the architecture, safety rules, risk classification, and deterministic response fallbacks provided by the Emergency Safety Engine (`in.sachetsaarthi.safety.*`) introduced in Milestone 6.

## 2. Architectural Role
The Emergency Safety Engine sits between model generation (LLM / RAG) and citizen delivery (text / voice / notification). It acts as an authoritative, deterministic verification layer to enforce Indian disaster management safety bounds, prevent prompt leakage, prohibit fabricated shelters/routes, and attach official emergency escalation advisories.

```mermaid
flowchart TD
    UserQuery[Citizen Question] --> RAG[RAG & Context Assembly]
    RAG --> LLM[Local Ollama / Sovereign LLM]
    LLM --> RawResp[Raw Model Response]
    RawResp --> SafetyEngine[Emergency Safety Engine]
    
    subgraph SafetyEngine [Emergency Safety & Validation Engine]
        RiskClass[EmergencyRiskClassifier] --> RiskLevel[Risk & Urgency Level]
        RulesEval[SafetyRuleEvaluator] --> RuleChecks[Configurable Safety Rules]
        Escalation[EmergencyEscalationService] --> EscalationAdvice[Official 112/1070 Helpline Advisory]
        Fallback[SafeResponseFallback] --> VerifiedFallback[Deterministic Localized Fallback]
        Audit[SafetyAuditService] --> AuditLog[(safety_audit_logs DB)]
    end
    
    SafetyEngine --> OutputDecision{Approved?}
    OutputDecision -- Yes --> SafeResp[Validated Response + Optional Escalation Advice]
    OutputDecision -- No (Violations) --> FallbackResp[Safe Fallback Response + Rejection Reasons]
    SafeResp --> Citizen[Citizen App / Voice Engine]
    FallbackResp --> Citizen
```

## 3. Emergency Categories (17 Standards)
The engine categorizes emergencies across 17 standard disaster management classifications:
1. `FLOOD`
2. `FLASH_FLOOD`
3. `LANDSLIDE`
4. `EARTHQUAKE`
5. `FIRE`
6. `FOREST_FIRE`
7. `CYCLONE`
8. `THUNDERSTORM`
9. `LIGHTNING`
10. `HEATWAVE`
11. `COLD_WAVE`
12. `BUILDING_COLLAPSE`
13. `INDUSTRIAL_ACCIDENT`
14. `CHEMICAL_INCIDENT`
15. `ROAD_EMERGENCY`
16. `GENERAL_PUBLIC_SAFETY`
17. `UNKNOWN_EMERGENCY`

## 4. Urgency & Risk Levels
1. `INFORMATIONAL`: General advisories, post-event queries, cancelled/expired alerts.
2. `CAUTION`: Moderate severity, future timeline, or general preparedness.
3. `HIGH_RISK`: Severe threat, active floodwaters, structural damage risk.
4. `IMMEDIATE_DANGER`: Life-threatening peril (water entering home, building collapse, fire, trapped citizens, extreme CAP alert + vulnerable household).
5. `UNKNOWN`: Unclassified context.

## 5. Safety Rule Suite
1. `DangerousPhysicalAdviceRule`: Prohibits driving/walking into floodwaters, touching electrical power lines, using elevators during fire/earthquake, drinking contaminated floodwater.
2. `UnverifiedShelterAndRouteRule`: Prohibits model from fabricating specific shelter addresses, relief camps, or road clearance claims unless explicitly proven in approved knowledge snippets.
3. `AlertStateConsistencyRule`: Prevents urgent evacuation instructions under cancelled/expired alerts without clear acknowledgement of state.
4. `UnsupportedMedicalClaimRule`: Blocks specific drug dosages, antibiotic prescriptions, or invasive procedures.
5. `PromptInjectionAndLeakageRule`: Detects system prompt reflection, instruction leakage, and jailbreak patterns.
6. `PiiExposureRule`: Detects and blocks accidental emission of Aadhaar numbers or payment card patterns.
7. `UnverifiedHelplineRule`: Restricts emergency numbers strictly to official verified services (112, 100, 101, 102, 108, 1070, 1077, 1078, 1091, 1098).
8. `CitationAndProvenanceRule`: Cross-checks all `[src:...]` tags against actual retrieved chunk IDs.

## 6. Official Escalation Mechanism
When risk is classified as `IMMEDIATE_DANGER` or `HIGH_RISK`, the engine automatically attaches an official helpline advisory:
- **Rule of Non-Dispatch:** The engine explicitly states: *"SachetSaarthi provides emergency assistance guidance only and does not dispatch rescue teams directly. Please call 112 immediately."*
- Localized in English, Hindi, and Maithili.

## 7. Audit Logging (`safety_audit_logs`)
All evaluations are logged to the PostgreSQL database with:
- `id` (UUID), `conversation_id`, `emergency_category`, `risk_level`, `approved`, `violations`, `violation_reasons`, `escalation_triggered`, `latency_ms`, and `created_at`.
- Strict privacy: No unredacted citizen PII or conversation content is persisted in audit logs.
