# IRS Role Mapping & Organizational Structure

## 1. Overview & Statutory Distinction

In accordance with National Disaster Management Authority (NDMA) Incident Response System (IRS) guidelines, SACHETSAARTHI maintains an administrative hierarchy mapping across State, District, and Tehsil/Sub-District levels.

> [!IMPORTANT]
> **Statutory IRS Authority Boundary:**  
> The application distinguishes strictly between:
> 1. **Application Account Role** (e.g. `SUPER_ADMIN`, `OPERATOR`, `AUDITOR`)
> 2. **Proposed IRS Functional Mapping** (operational draft role suggestion)
> 3. **Officially Designated IRS Appointment** (recorded official administrative designation)
> 
> The system never asserts statutory emergency powers merely because an application administrator assigns a user profile.

---

## 2. Supported IRS Positions

The platform models 20 distinct IRS positions categorized across Command Staff and General Staff sections:

### Command Staff
1. **Incident Commander (IC):** Overall direction, IRT activation, policy decisions.
2. **Deputy Incident Commander:** Acts with delegated authority in IC absence.
3. **Information & Media Officer:** Citizen communication, official press advisories.
4. **Liaison Officer:** Inter-agency coordination (NDRF, SDRF, Armed Forces, NGOs).

### Operations Section
5. **Operations Section Chief (OSC):** Direction of all tactical rescue and evacuation actions.
6. **Ground Support Unit Leader:** Field mobility, boats, utility vehicles.
7. **Transport Branch Director:** Mass transit coordination for evacuation.
8. **Staging Area Manager:** Tactical staging of boats, divers, search equipment.
9. **Nodal Officer, Air Operations:** Aerial reconnaissance and air-drop coordination.

### Planning Section
10. **Planning Section Chief (PSC):** Incident Action Plan (IAP) formulation.
11. **Situation Unit Leader:** Field intelligence collection, hazard mapping, damage tracking.
12. **Resource Unit Leader:** Tracking active status of deployed assets and personnel.
13. **Documentation Unit Leader:** Operational event archiving, historical audit trail.
14. **Demobilisation Unit Leader:** Orderly release and replenishment of resources.

### Logistics Section
15. **Logistics Section Chief (LSC):** Supply chain, relief provision, staging.
16. **Resource Provisioning Unit:** Sourcing boats, life jackets, heavy equipment.
17. **Facilities Unit:** Emergency shelter capacity, camp setup, hygiene infrastructure.
18. **Food Unit:** Mass feeding, dry rations, clean drinking water distribution.
19. **Medical Unit Leader:** Frontline triage, emergency medical supplies, ambulance routing.
20. **Communication Unit Leader:** Radio repeater setup, backup satellite / VHF links.

---

## 3. Data Schema & Assignment Flow

IRS roles and assignments are persisted in:
- `administrative_units`: Multi-tier administrative geography (`STATE`, `DISTRICT`, `SUB_DISTRICT_TEHSIL`).
- `irs_role_definitions`: Role code, section, responsibilities, and display ordering.
- `irs_personnel`: Frontline personnel, contact phone, department, availability.
- `incident_irs_assignments`: Active assignment linking incident, role, and personnel with `assignment_type` (`OFFICIAL_DESIGNATION`, `PROPOSED_MAPPING`, `APPLICATION_USER`).
- `operational_audit_events`: Tamper-evident operational audit trail recording every activation, delegation, and role reassignment.
