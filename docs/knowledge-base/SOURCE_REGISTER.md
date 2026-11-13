# SachetSaarthi Authoritative Source Register

**Version:** 2026.11-rc1  
**Catalog Status:** OFFICIALLY APPROVED FOR OFFLINE RUNTIME  

---

## 1. Registry Table

| Source ID | Document Title | Issuing Authority | Year / Revision | License / Provenance | Approval Status |
| :--- | :--- | :--- | :--- | :--- | :--- |
| `NIDM-DOS-2024` | *Do's and Don'ts for Common Disasters* | National Institute of Disaster Management (NIDM) | 2024 | Government Open Data / IEC Public Domain | `APPROVED_FOR_USE` |
| `NDMA-SACHET-2026` | *NDMA SACHET Citizen Hazard Protocols and Do's & Don'ts* | National Disaster Management Authority (NDMA) | 2026 | Official CAP Dissemination Protocol | `APPROVED_FOR_USE` |
| `MHA-ERSS-112` | *Emergency Response Support System (ERSS) Standard Operating Procedure* | Ministry of Home Affairs (MHA) | 2025 | Official Police & Disaster Coordination | `APPROVED_FOR_USE` |
| `NDMA-NDMP-2019` | *National Disaster Management Plan (NDMP)* | NDMA, Government of India | 2019 (Rev 2023) | Statutory National Disaster Plan | `APPROVED_FOR_USE` |
| `IMD-CYCLONE-SOP` | *Standard Operating Procedure for Cyclone Warning in India* | India Meteorological Department (IMD) | 2024 | MoES National Weather Service | `APPROVED_FOR_USE` |
| `CWC-FLOOD-MANUAL` | *Manual for Flood Forecasting and Inundation Monitoring* | Central Water Commission (CWC) | 2023 | Ministry of Jal Shakti | `APPROVED_FOR_USE` |
| `INCOIS-TSUNAMI-2023` | *Standard Operating Procedure for Tsunami Early Warning in India* | Indian National Centre for Ocean Information Services (INCOIS) | 2023 | MoES Ocean Information System | `APPROVED_FOR_USE` |
| `WHO-DISASTER-PH-2020` | *Public Health Action During Emergencies and Disasters* | World Health Organization (WHO) | 2020 | Public Health Guidelines Open Access | `APPROVED_FOR_USE` |
| `IFRC-FIRST-AID-2020` | *International First Aid, Resuscitation, and Education Guidelines* | International Federation of Red Cross (IFRC) | 2020 | Humanitarian First Aid Open Access | `APPROVED_FOR_USE` |

---

## 2. Integrity Verification & Content Checksums

All offline knowledge base files packaged in the Spring Boot JAR are tracked by SHA-256 hashes inside `knowledge-base/manifest.json`:

```json
{
  "manifest_version": "1.0.0",
  "knowledge_version": "2026.11-rc1",
  "files": [
    {
      "path": "answer-cards/master-cards.json",
      "sha256": "853A20D7D8C19804B04963CC2BD069FE97F31FE45F27BE8BE7DF5BD4AFDDA1FF"
    },
    {
      "path": "sources/source-registry.json",
      "sha256": "3AEED1DDB5D8C6F48F69361EC861E587CEE4F9E3CC85FEEFA5225BCB2CDC09D8"
    },
    {
      "path": "translations/glossary.json",
      "sha256": "366F7A635E56A4F24671AE62820DA921B0F2F8A09DA0A89D664B17C4015D55FD"
    }
  ]
}
```
