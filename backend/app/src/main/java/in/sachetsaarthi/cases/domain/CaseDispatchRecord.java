package in.sachetsaarthi.cases.domain;

import jakarta.persistence.*;
import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "case_dispatch_records")
public class CaseDispatchRecord {

    @Id
    private UUID id;

    @Column(name = "case_id", nullable = false)
    private UUID caseId;

    @Column(name = "incident_id", nullable = false)
    private UUID incidentId;

    @Column(name = "team_name", nullable = false, length = 128)
    private String teamName;

    @Column(name = "lead_officer_name", nullable = false)
    private String leadOfficerName;

    @Column(name = "contact_phone", nullable = false, length = 32)
    private String contactPhone;

    @Column(name = "equipment_deployed", columnDefinition = "TEXT")
    private String equipmentDeployed;

    @Column(name = "authorized_by", nullable = false)
    private String authorizedBy;

    @Column(name = "dispatched_at", nullable = false)
    private Instant dispatchedAt;

    @Column(name = "team_arrived_at")
    private Instant teamArrivedAt;

    @Column(name = "mission_completed_at")
    private Instant missionCompletedAt;

    @Column(columnDefinition = "TEXT")
    private String notes;

    @Column(name = "created_at", nullable = false)
    private Instant createdAt;

    public CaseDispatchRecord() {
        this.id = UUID.randomUUID();
        this.dispatchedAt = Instant.now();
        this.createdAt = Instant.now();
    }

    public CaseDispatchRecord(UUID id, UUID caseId, UUID incidentId, String teamName,
                              String leadOfficerName, String contactPhone, String equipmentDeployed,
                              String authorizedBy, String notes) {
        this.id = id != null ? id : UUID.randomUUID();
        this.caseId = caseId;
        this.incidentId = incidentId;
        this.teamName = teamName;
        this.leadOfficerName = leadOfficerName;
        this.contactPhone = contactPhone;
        this.equipmentDeployed = equipmentDeployed;
        this.authorizedBy = authorizedBy;
        this.dispatchedAt = Instant.now();
        this.notes = notes;
        this.createdAt = Instant.now();
    }

    public UUID getId() { return id; }
    public void setId(UUID id) { this.id = id; }

    public UUID getCaseId() { return caseId; }
    public void setCaseId(UUID caseId) { this.caseId = caseId; }

    public UUID getIncidentId() { return incidentId; }
    public void setIncidentId(UUID incidentId) { this.incidentId = incidentId; }

    public String getTeamName() { return teamName; }
    public void setTeamName(String teamName) { this.teamName = teamName; }

    public String getLeadOfficerName() { return leadOfficerName; }
    public void setLeadOfficerName(String leadOfficerName) { this.leadOfficerName = leadOfficerName; }

    public String getContactPhone() { return contactPhone; }
    public void setContactPhone(String contactPhone) { this.contactPhone = contactPhone; }

    public String getEquipmentDeployed() { return equipmentDeployed; }
    public void setEquipmentDeployed(String equipmentDeployed) { this.equipmentDeployed = equipmentDeployed; }

    public String getAuthorizedBy() { return authorizedBy; }
    public void setAuthorizedBy(String authorizedBy) { this.authorizedBy = authorizedBy; }

    public Instant getDispatchedAt() { return dispatchedAt; }
    public void setDispatchedAt(Instant dispatchedAt) { this.dispatchedAt = dispatchedAt; }

    public Instant getTeamArrivedAt() { return teamArrivedAt; }
    public void setTeamArrivedAt(Instant teamArrivedAt) { this.teamArrivedAt = teamArrivedAt; }

    public Instant getMissionCompletedAt() { return missionCompletedAt; }
    public void setMissionCompletedAt(Instant missionCompletedAt) { this.missionCompletedAt = missionCompletedAt; }

    public String getNotes() { return notes; }
    public void setNotes(String notes) { this.notes = notes; }

    public Instant getCreatedAt() { return createdAt; }
    public void setCreatedAt(Instant createdAt) { this.createdAt = createdAt; }
}
