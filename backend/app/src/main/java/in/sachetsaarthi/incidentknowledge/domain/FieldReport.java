package in.sachetsaarthi.incidentknowledge.domain;

import jakarta.persistence.*;
import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "field_reports")
public class FieldReport {

    @Id
    private UUID id;

    @Column(name = "incident_id", nullable = false)
    private UUID incidentId;

    @Column(name = "reporter_name", nullable = false)
    private String reporterName;

    @Column(name = "reporter_role", nullable = false)
    private String reporterRole;

    @Column(name = "reporter_phone")
    private String reporterPhone;

    @Enumerated(EnumType.STRING)
    @Column(name = "report_type", nullable = false)
    private FieldReportType reportType;

    @Column(name = "location_text", nullable = false, columnDefinition = "TEXT")
    private String locationText;

    @Column(name = "latitude")
    private Double latitude;

    @Column(name = "longitude")
    private Double longitude;

    @Column(name = "observations", nullable = false, columnDefinition = "TEXT")
    private String observations;

    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false)
    private FieldReportStatus status;

    @Column(name = "verified_by")
    private String verifiedBy;

    @Column(name = "verified_at")
    private Instant verifiedAt;

    @Column(name = "verification_notes", columnDefinition = "TEXT")
    private String verificationNotes;

    @Column(name = "promoted_to_knowledge_id")
    private UUID promotedToKnowledgeId;

    @Column(name = "is_demonstration", nullable = false)
    private boolean demonstration;

    @Column(name = "created_at", nullable = false)
    private Instant createdAt;

    public FieldReport() {
    }

    public FieldReport(UUID id, UUID incidentId, String reporterName, String reporterRole,
                       String reporterPhone, FieldReportType reportType, String locationText,
                       Double latitude, Double longitude, String observations) {
        this.id = id != null ? id : UUID.randomUUID();
        this.incidentId = incidentId;
        this.reporterName = reporterName;
        this.reporterRole = reporterRole != null ? reporterRole : "FIELD_PERSONNEL";
        this.reporterPhone = reporterPhone;
        this.reportType = reportType != null ? reportType : FieldReportType.GENERAL_OBSERVATION;
        this.locationText = locationText;
        this.latitude = latitude;
        this.longitude = longitude;
        this.observations = observations;
        this.status = FieldReportStatus.SUBMITTED;
        this.demonstration = false;
        this.createdAt = Instant.now();
    }

    // Getters and Setters
    public UUID getId() { return id; }
    public void setId(UUID id) { this.id = id; }

    public UUID getIncidentId() { return incidentId; }
    public void setIncidentId(UUID incidentId) { this.incidentId = incidentId; }

    public String getReporterName() { return reporterName; }
    public void setReporterName(String reporterName) { this.reporterName = reporterName; }

    public String getReporterRole() { return reporterRole; }
    public void setReporterRole(String reporterRole) { this.reporterRole = reporterRole; }

    public String getReporterPhone() { return reporterPhone; }
    public void setReporterPhone(String reporterPhone) { this.reporterPhone = reporterPhone; }

    public FieldReportType getReportType() { return reportType; }
    public void setReportType(FieldReportType reportType) { this.reportType = reportType; }

    public String getLocationText() { return locationText; }
    public void setLocationText(String locationText) { this.locationText = locationText; }

    public Double getLatitude() { return latitude; }
    public void setLatitude(Double latitude) { this.latitude = latitude; }

    public Double getLongitude() { return longitude; }
    public void setLongitude(Double longitude) { this.longitude = longitude; }

    public String getObservations() { return observations; }
    public void setObservations(String observations) { this.observations = observations; }

    public FieldReportStatus getStatus() { return status; }
    public void setStatus(FieldReportStatus status) { this.status = status; }

    public String getVerifiedBy() { return verifiedBy; }
    public void setVerifiedBy(String verifiedBy) { this.verifiedBy = verifiedBy; }

    public Instant getVerifiedAt() { return verifiedAt; }
    public void setVerifiedAt(Instant verifiedAt) { this.verifiedAt = verifiedAt; }

    public String getVerificationNotes() { return verificationNotes; }
    public void setVerificationNotes(String verificationNotes) { this.verificationNotes = verificationNotes; }

    public UUID getPromotedToKnowledgeId() { return promotedToKnowledgeId; }
    public void setPromotedToKnowledgeId(UUID promotedToKnowledgeId) { this.promotedToKnowledgeId = promotedToKnowledgeId; }

    public boolean isDemonstration() { return demonstration; }
    public void setDemonstration(boolean demonstration) { this.demonstration = demonstration; }

    public Instant getCreatedAt() { return createdAt; }
    public void setCreatedAt(Instant createdAt) { this.createdAt = createdAt; }
}
