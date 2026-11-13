# Multilingual & Regional Language Intelligence Architecture — SachetSaarthi

---

### 1. Document Title & Purpose
This document specifies the multilingual and regional language architecture for SachetSaarthi (`in.sachetsaarthi.multilingual.*`), designed to provide natural, contextual, accessible emergency communications in English, Hindi, Maithili, and 10 additional Indian regional languages.

---

### 2. Supported Languages Matrix

| Code | English Name | Native Name | Script | Operational Readiness |
|------|--------------|-------------|--------|-----------------------|
| `en` | English | English | Latin | PRODUCTION_READY |
| `hi` | Hindi | हिन्दी | Devanagari | PRODUCTION_READY |
| `mai`| Maithili | मैथिली | Devanagari | EXPERIMENTAL (Transparency Notice) |
| `bn` | Bengali | বাংলা | Bengali | FUTURE_INTEGRATION |
| `mr` | Marathi | मराठी | Devanagari | FUTURE_INTEGRATION |
| `ta` | Tamil | தமிழ் | Tamil | FUTURE_INTEGRATION |
| `te` | Telugu | తెలుగు | Telugu | FUTURE_INTEGRATION |
| `gu` | Gujarati | ગુજરાતી | Gujarati | FUTURE_INTEGRATION |
| `or` | Odia | ଓଡ଼ିଆ | Odia | FUTURE_INTEGRATION |
| `pa` | Punjabi | ਪੰਜਾਬੀ | Gurmukhi | FUTURE_INTEGRATION |
| `kn` | Kannada | ಕನ್ನಡ | Kannada | FUTURE_INTEGRATION |
| `ml` | Malayalam | മലയാളം | Malayalam | FUTURE_INTEGRATION |
| `as` | Assamese | অসমীয়া | Bengali-Assamese | FUTURE_INTEGRATION |

---

### 3. Core Engine Architecture

```mermaid
flowchart TD
    CitizenInput[Citizen Input - Text or Transcribed Voice] --> Analyzer[MultilingualQuestionAnalyzer\nScript, Markers & Code-Switching]
    
    subgraph MultiEngine [Multilingual & Regional Intelligence Engine]
        ScriptDetect[Script Detection: Devanagari, Latin, Mixed]
        CSDetect[Code-Switching Detection: Hinglish, Maithili-Hindi]
        Preserver[EmergencyTerminologyPreserver\nLock Helplines 112/1070, Alert IDs, Metrics]
        Simplifier[SimpleLanguageFilter\nBureaucratic Jargon to Citizen Language]
        QualityAssessor[RegionalLanguageQualityAssessor\nMaithili Vocabulary Density & Script Validation]
    end
    
    Analyzer --> ScriptDetect
    Analyzer --> CSDetect
    MultiEngine --> PromptGen[Grounded Prompt Assembly]
    PromptGen --> OutputVerification[Translation & Simplification Output]
    OutputVerification --> Preserver
    OutputVerification --> Simplifier
    OutputVerification --> QualityAssessor
```

---

### 4. Code-Switching & Dialect Recognition
- **Hinglish Identification:** Detects Latin-script queries containing phonetic Hindi emergency keywords (e.g., *"flood situation me bacha ke leke kya kare"*).
- **Mixed Maithili-Hindi:** Identifies mixed regional queries (e.g., *"hamar ghar me paani ghus gaya hai"*), routing appropriately while preserving Devanagari context.
- **Pure Maithili Markers:** Evaluates native vocabulary markers (`अछि`, `छथि`, `हमर`, `अहाँ`, `कतय`, `जाउ`, `नहि`, `आबि`, `की करी`, `बाढ़ि`, `ठाम`).

---

### 5. Plain Language Emergency Simplification (`SimpleLanguageFilter`)
Replaces confusing administrative terms with clear citizen directives:
- *"fluvial inundation"* -> *"river flooding"*
- *"inundation depth"* -> *"floodwater level"*
- *"precipitation anomaly"* -> *"heavy rainfall"*
- *"proceed to designated refuge facility"* -> *"go to safe emergency shelter"*
- *"terminate utility supply connections"* -> *"switch off electricity and gas"*
- *"जलप्लावन"* -> *"बाढ़"*
- *"अतिवृष्टि"* -> *"बहुत भारी बारिश"*
- *"विद्युत संचरण विच्छेद"* -> *"बिजली बंद करना"*

---

### 6. Emergency Entity Preservation (`EmergencyTerminologyPreserver`)
Ensures that throughout multilingual translation, simplification, and generation:
- Official helplines (`112`, `1070`, `1078`, `101`, `102`, `108`) are 100% preserved.
- Metric measurements (`50mm`, `10 km`, `4 hours`) are strictly locked.
- Authoritative alert IDs are never modified or hallucinated.

---

### 7. REST APIs
- `POST /api/v1/multilingual/detect`: Detects language, script, code-switching type, and confidence.
- `POST /api/v1/multilingual/simplify`: Simplifies technical/bureaucratic terms into plain citizen phrases.
- `GET /api/v1/multilingual/evaluate`: Runs benchmark against version-controlled disaster queries and returns actual measured accuracy.
- `GET /api/v1/multilingual/languages`: Returns all 13 supported Indian languages with readiness levels.
