# SACHETSAARTHI — Demonstration Data Register

> **Status:** AUDITED & COMPLIANT  
> **Mandatory Notice:**  
> **DEMONSTRATION DATA — NOT LIVE OPERATIONAL INFORMATION**  
> All records listed below are provided solely for development verification, automated testing, and training simulations. They must never be interpreted as live operational emergency declarations.

---

## 1. Compliance Statement

In compliance with **Rule 2.3** ("Seed data must be clearly marked as demonstration data") and **Rule 10** ("Do not convert demonstration data into real operational information"):

1. Every seed table in `V12__demo_seed_data.sql` and `backend/app/src/main/resources/data-h2.sql` includes an explicit boolean flag: `is_demonstration = true`.
2. Every incident title contains an explicit demonstration prefix: `[DEMO]`.
3. The frontend displays visual warning badges (`[DEMO]`) whenever demonstration records are rendered in responder or citizen dashboards.

---

## 2. Complete Inventory of Demonstration Records

### 2.1 Demonstration Incidents (`incidents`)

| Field | Record 1 |
|---|---|
| **ID** | `22222222-2222-2222-2222-222222222201` |
| **Incident Number** | `INC-2026-FL01` |
| **Title** | `[DEMO] North Bihar Kamla-Balan Flash Inundation Incident` |
| **Disaster Type** | `FLOOD` |
| **Severity** | `SEVERE` |
| **Status** | `ACTIVE` |
| **Command Center** | Darbhanga District Collectorate (`11111111-1111-1111-1111-111111111102`) |
| **Incident Commander** | Sri Rajiv Raushan, IAS (DM & IC) |
| **IRT Activated** | `true` |
| **Demonstration Flag** | `is_demonstration = true` |
| **Notice** | **DEMONSTRATION DATA — NOT LIVE OPERATIONAL INFORMATION** |

---

### 2.2 Demonstration Emergency Shelters (`emergency_shelters`)

| Shelter Code | Name | Capacity | Baseline Occupancy | Status | Verified Coordinates | Demonstration Flag |
|---|---|---|---|---|---|---|
| `SHELTER-DBG-01` | Kusheshwar Asthan High School Relief Camp | 600 | 280 (46.7%) | `ACTIVE` | `26.0142, 86.1895` | `is_demonstration = true` |
| `SHELTER-DBG-02` | Biraul Community Multipurpose Cyclone Shelter | 800 | 740 (92.5%) | `NEAR_CAPACITY` | `26.0380, 86.1510` | `is_demonstration = true` |
| `SHELTER-DBG-03` | PWD High Ground Inspection Bungalow Camp | 300 | 45 (15.0%) | `ACTIVE` | `26.0250, 86.1950` | `is_demonstration = true` |

> **Operational Notice:** All listed capacities, occupancy ratios, contact persons, and phone numbers are simulated for testing shelter recommendation algorithms.

---

### 2.3 Demonstration Evacuation Corridors & Hazards (`route_segments`, `hazard_zones`)

| Route / Zone ID | Name | Type | Physical Status | Surface Condition / Water Depth | Demonstration Flag |
|---|---|---|---|---|---|
| `99999999-...-9001` | SH-56 Kusheshwar Asthan to Biraul Link | Route Segment | `OPEN` | Dry, elevated asphalt highway. 0cm water depth. | `is_demonstration = true` |
| `99999999-...-9002` | Mahisoth Rural Road (Kusheshwar Asthan East) | Route Segment | `FLOODED` | Submerged 90cm under Kamla-Balan spillover. Velocity 2.5 m/s. Barred for vehicles/pedestrians. | `is_demonstration = true` |
| `aaaaaaaa-...-aaaa` | Mahisoth-Hirni Embankment Inundation Zone | Hazard Zone | `EXTREME` | 2,500m radius polygon, water depth approx 140cm. Evacuation ordered. | `is_demonstration = true` |

---

### 2.4 Demonstration Emergency Resources (`emergency_resources`)

| Resource ID | Resource Name | Category | Total Stock | Available | Reserved | Unit | Staging Location | Demonstration Flag |
|---|---|---|---|---|---|---|---|---|
| `77777777-...-7001` | NDRF Motorized Zodiac Rescue Boats (OBM) | Rescue Boats | 18 | 12 | 2 | Boats | Kusheshwar Asthan Boat Ghat | `is_demonstration = true` |
| `77777777-...-7002` | High-Buoyancy Adult & Child Life Jackets | Life Jackets | 450 | 320 | 50 | Units | Kusheshwar Block Store | `is_demonstration = true` |
| `77777777-...-7003` | 4x4 High-Ground Ambulances (ALS) | Ambulances | 6 | 4 | 1 | Vehicles | Biraul Sub-Divisional Hospital | `is_demonstration = true` |
| `77777777-...-7004` | Packaged 1L Drinking Water Pouches | Potable Water | 15,000 | 11,500 | 2,000 | Litres | District Relief Godown Darbhanga | `is_demonstration = true` |
| `77777777-...-7005` | Ready-to-Eat Flood Ration Packets (72hr) | Food Rations | 8,000 | 5,200 | 1,500 | Packets | District Relief Godown Darbhanga | `is_demonstration = true` |

---

### 2.5 Demonstration Rescue Cases (`rescue_cases`)

| Case Number | Channel | Category | Triage Priority | Status | Citizen Redacted | Masked Phone | Demonstration Flag |
|---|---|---|---|---|---|---|---|
| `CASE-2026-0001` | `VOICE_ASSISTANT` | `TRAPPED_PERSON` | `CRITICAL` | `DISPATCHED` | Citizen R. Devi | `+91-98XXXXX123` | `is_demonstration = true` |
| `CASE-2026-0002` | `TEXT_ASSISTANT` | `MEDICAL_EMERGENCY` | `HIGH` | `RECEIVED` | Citizen S. Kumar | `+91-97XXXXX884` | `is_demonstration = true` |
| `CASE-2026-0003` | `OPERATOR` | `EVACUATION_REQUEST` | `HIGH` | `RESOLVED` | Citizen M. Jha | `+91-94XXXXX552` | `is_demonstration = true` |

---

### 2.6 Demonstration Support Escalation Tickets (`support_tickets`)

| Ticket Number | Language | Category | Escalation Reason | Status | Assigned Operator |
|---|---|---|---|---|---|
| `TKT-2026-0001` | `hi` | `ROAD_STATUS` | `UNVERIFIED_LOCAL_CONDITION` | `VERIFIED` | Sri Rajesh Varma (Operator) |
| `TKT-2026-0002` | `hi` | `SHELTER_INQUIRY` | `UNVERIFIED_LOCAL_CONDITION` | `ASSIGNED` | Sri Rajesh Varma (Operator) |

---

### 2.7 Demonstration Verified Ground Bulletins (`incident_knowledge_records`)

| Bulletin ID | Title | Scope | Source Authority | Demonstration Flag |
|---|---|---|---|---|
| `dddddddd-...-0001` | SH-56 Kusheshwar Asthan - Biraul Highway Fully Operational | Highway corridor | PWD & Traffic Police Darbhanga | `is_demonstration = true` |
| `dddddddd-...-0002` | Kusheshwar Asthan High School Relief Camp Open with Medical Support | Town Area | District Administration Darbhanga | `is_demonstration = true` |

---

## 3. Production Deployment Cleansing Procedure

Prior to executing a live disaster activation:
1. Ensure the application profile is set to `production` or `postgres` with seed script disabled:
   ```properties
   spring.flyway.placeholders.seed-demo-data=false
   ```
2. Run database purge utility:
   ```sql
   DELETE FROM citizen_assistance_outcomes WHERE case_id IN (SELECT id FROM rescue_cases WHERE is_demonstration = true);
   DELETE FROM case_dispatch_records WHERE is_demonstration = true;
   DELETE FROM rescue_cases WHERE is_demonstration = true;
   DELETE FROM support_tickets WHERE incident_id = '22222222-2222-2222-2222-222222222201';
   DELETE FROM resource_allocations WHERE incident_id = '22222222-2222-2222-2222-222222222201';
   DELETE FROM emergency_resources WHERE is_demonstration = true;
   DELETE FROM route_segments WHERE is_demonstration = true;
   DELETE FROM hazard_zones WHERE is_demonstration = true;
   DELETE FROM emergency_shelters WHERE is_demonstration = true;
   DELETE FROM incidents WHERE is_demonstration = true;
   ```
