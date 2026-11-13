# GIS and Location — SachetSaarthi

## 1. Document Title

GIS and Location — SachetSaarthi

## 2. Purpose

This document defines the geographic information system (GIS) and location assistance architecture for SachetSaarthi. Location is used to understand which geographic warning applies to a citizen.

## 3. Location Access

- Permission-based location access (Android Location API).
- Citizen grants permission explicitly.
- Approximate versus precise location: prefer approximate where sufficient.
- Location freshness: check timestamp before use.
- User confirmation of location where necessary.
- Location used only for alert matching, not for tracking.

## 4. Geographic Operations

| Operation | Description | Technology |
|-----------|-------------|------------|
| Point-in-polygon | Check if citizen location is within alert polygon | PostGIS |
| Alert polygon intersection | Check if alert area intersects citizen's area | PostGIS |
| Coordinate validation | Validate lat/long ranges | Application logic |
| Location uncertainty | Handle GPS accuracy/uncertainty | Application logic |

## 5. PostGIS

- Primary geographic database extension.
- Supports point-in-polygon and polygon intersection.
- Geographic indexes for performance.
- Coordinate reference system: WGS 84 (EPSG:4326).

## 6. Location Limitations

| Limitation | Handling |
|------------|----------|
| Indoor GPS | GPS inaccurate indoors; use approximate location or user input. |
| GPS failure | Degrade gracefully; ask citizen to confirm area manually. |
| Location uncertainty | Communicate uncertainty; don't act on imprecise location alone. |
| No location | Allow manual area selection; don't block app. |

## 7. Safety Constraints

- Shelters, routes, and rescue locations presented ONLY if supplied by verified and authorized sources.
- Do NOT implement a route recommendation engine that claims a road or evacuation route is safe without trusted, current evidence.
- Do not invent shelter or rescue locations.

## 8. Privacy

- Location permission handled explicitly.
- Data minimization: only store location needed for alert matching.
- No location tracking without consent.
- Location data subject to retention and deletion policies.

## 9. Related Documents

- [../SYSTEM_ARCHITECTURE.md](#../../SYSTEM_ARCHITECTURE.md) — Layer 3 (GIS Integration).
- [../architecture/MODULE_RESPONSIBILITIES.md](../architecture/MODULE_RESPONSIBILITIES.md) — gis module.
- [../alerts/ALERT_SOURCE_STRATEGY.md](../alerts/ALERT_SOURCE_STRATEGY.md) — Alert areas (polygon, circle).
- [DATABASE_DESIGN.md](../backend/DATABASE_DESIGN.md) — alert_areas, PostGIS indexes.
- [API_DESIGN.md](../backend/API_DESIGN.md) — Location-based alert API.
- [ANDROID_ARCHITECTURE.md](../mobile/ANDROID_ARCHITECTURE.md) — Android Location API.
- [PRIVACY_AND_DATA_PROTECTION.md](../security/PRIVACY_AND_DATA_PROTECTION.md) — Location privacy.
- [NON_NEGOTIABLE_RULES.md](../../NON_NEGOTIABLE_RULES.md) — Rule 5 (no invented routes/shelters).
