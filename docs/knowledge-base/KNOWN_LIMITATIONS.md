# SachetSaarthi Offline Emergency Knowledge Base — Known Limitations

**Version:** 2026.11-rc1  
**Target:** Edge, Mobile, and Disconnected Municipal Command Centers  

---

## 1. Static Knowledge vs Live Telemetry Boundary

| Capability | Offline Knowledge Base Status | Operational Guidance |
| :--- | :--- | :--- |
| **Hazard Do's & Don'ts** | Fully Available | Grounded in official NDMA/NIDM published manuals. |
| **Survival Steps & First Aid** | Fully Available | Drop/Cover/Hold, Crawl under smoke, Disinfection steps. |
| **National Helplines** | Fully Available | 112 (ERSS), 101 (Fire), 108 (Ambulance), 1070 (SEOC). |
| **Active Road & Highway Closures**| **UNAVAILABLE OFFLINE** | Citizens must not assume open routes. Listen to All India Radio. |
| **River Gauge Depths & CWC Feeds**| **UNAVAILABLE OFFLINE** | River water levels require real-time hydrometric telemetry. |
| **Relief Camp Vacancies & Beds** | **UNAVAILABLE OFFLINE** | Local administration allocates shelter vacancies physically. |
| **Rescue Boat/NDRF Dispatch** | **UNAVAILABLE OFFLINE** | System cannot dispatch assets. Citizens must call 112 directly. |

---

## 2. Speech & Dialect Considerations

1. **Regional ASR Accents**:
   - The local Whisper ASR models (`base` / `small`) have high accuracy for standard Hindi and English.
   - For heavily colloquial Maithili spoken in rural floodplains, acoustic background noise (rain, wind, thunder) can increase word error rate (WER).
   - *Mitigation*: The `glossary.json` contains phonetic confusion variants (`"badh"`, `"bad"`, `"sailab"`, `"dah"`, `"bhuindol"`) and the UI includes a manual transcription review option (`Review transcript before sending`).
2. **Text-to-Speech Prosody**:
   - Spoken Hindi and English use Piper neural voices or Windows SAPI/eSpeak-ng fallback.
   - For Maithili, Piper synthesizes using high-clarity Indic acoustic models with Hindi-phonetic approximation when dedicated Maithili voice checkpoints are unseeded.

---

## 3. Recommended Maintenance & Sync Cadence

1. **Content Validity Period**: 12 months from review date. Current package valid until `2027-05-06`.
2. **Sync Trigger**: Whenever online connectivity is restored for > 3 minutes, client PWA checks `/api/v1/offline/manifest` to download updated delta packs.
3. **Integrity Monitoring**: Any modification to card text requires updating `manifest.json` and generating new SHA-256 checksums to prevent offline poisoning or tampering.
