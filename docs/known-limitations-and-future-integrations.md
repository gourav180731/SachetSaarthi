# Known Limitations and Future Integrations

## 1. Known Current Limitations

1. **Local Standalone Speech Models:**
   - FasterWhisper neural inference and Piper TTS models require downloading ONNX checkpoints (~75MB–500MB). In sandboxed environments lacking outbound network access, the system seamlessly uses the verified deterministic fallback synthesizer.
2. **PostGIS Geometries in Memory Mode:**
   - When running on Spring profile `h2` for local development without Docker, latitude and longitude coordinates are stored and queried directly via Haversine and bounding-box queries, while PostgreSQL/PostGIS spatial extensions (`ST_DWithin`, `ST_Intersects`) are used in production PostgreSQL environments.
3. **Statutory IRS Authority Boundary:**
   - The application does not automatically confer legal statutory powers under the Disaster Management Act, 2005. It provides an operational accountability framework mapping appointments designated by competent authorities.

---

## 2. Planned Sovereign Integrations

1. **C-DOT CAP Ingestion & Cell Broadcast:**
   Direct bi-directional hook to National Disaster Alert Portal (NDAP) and C-DOT Cell Broadcast Service (CBS) for geo-targeted cell tower emergency alerts.
2. **ERSS 112 Direct Computer-Aided Dispatch (CAD) Integration:**
   Seamless forwarding of Outcome C critical distress cases to State Emergency Response Support System (ERSS 112) via standardized APCO/NENA CAD protocols.
3. **ISRO Bhuvan / MOSDAC Satellite Feeds:**
   Ingestion of near-real-time satellite inundation vectors from the National Remote Sensing Centre (NRSC) into `hazard_zones` for automated evacuation route rerouting.
4. **Offline Bluetooth Mesh / Wi-Fi Direct Sync:**
   P2P mesh propagation of distress packets across citizen handsets in zero-cellular flood zones until a single connected node syncs with the central server.
