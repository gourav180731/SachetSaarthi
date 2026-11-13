# Emergency Shelters & Evacuation Management

## 1. Emergency Shelters Subsystem

Emergency relief shelters provide safe temporary refuge, medical care, and food distribution. The shelter registry is persisted in `emergency_shelters` with real-time occupancy logging in `shelter_occupancy_logs`.

### Key Capabilities
- **Designated Capacity vs. Current Occupancy:** Prevents overcrowding and triggers automated status transitions (`ACTIVE` ──► `NEAR_CAPACITY` at >=80% ──► `FULL` at >=100%).
- **Occupancy Audit Trail:** Every change records previous occupancy, new occupancy, change delta, reason, and accountable Facilities Unit operator.
- **Amenity Tracking:** Explicit boolean indicators for Medical Post, Food Provision, Drinking Water, Sanitation, Generator Power Backup, and Wheelchair/Disabled Accessibility.

---

## 2. Evacuation Routes & GIS Hazard Intersections

Evacuation corridors are maintained in `route_segments` and evaluated against active `hazard_zones`.

### Route Safety Evaluation
- Route status values: `OPEN`, `CAUTION`, `RESTRICTED`, `BLOCKED`, `UNDER_REPAIR`.
- If an active hazard zone (such as an embankment breach or flash flood) intersects a route segment:
  - Route status is automatically flagged as `BLOCKED` or `CAUTION`.
  - Water depth in centimeters is recorded.
  - An official detour/alternative diversion note is attached.
- The AI assistant is forbidden by `UnverifiedShelterAndRouteRule` from advising citizens to navigate any blocked or unverified road.
