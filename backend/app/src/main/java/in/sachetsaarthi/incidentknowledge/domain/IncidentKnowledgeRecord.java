package in.sachetsaarthi.incidentknowledge.domain;

import jakarta.persistence.*;
import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "incident_knowledge_records")
public class IncidentKnowledgeRecord {

    @Id
    private UUID id;

    @Column(name = "incident_id", nullable = false)
    private UUID incidentId;

    @Column(name = "title", nullable = false)
    private String title;

    @Enumerated(EnumType.STRING)
    @Column(name = "knowledge_type", nullable = false)
    private IncidentKnowledgeType knowledgeType;

    @Column(name = "summary_text", nullable = false, columnDefinition = "TEXT")
    private String summaryText;

    @Column(name = "detailed_instructions", columnDefinition = "TEXT")
    private String detailedInstructions;

    @Column(name = "geographic_scope", nullable = false)
    private String geographicScope;

    @Column(name = "latitude")
    private Double latitude;

    @Column(name = "longitude")
    private Double longitude;

    @Column(name = "radius_meters")
    private Double radiusMeters;

    @Column(name = "source_organization", nullable = false)
    private String sourceOrganization;

    @Column(name = "observed_at", nullable = false)
    private Instant observedAt;

    @Column(name = "verified_by", nullable = false)
    private String verifiedBy;

    @Column(name = "valid_from", nullable = false)
    private Instant validFrom;

    @Column(name = "valid_until", nullable = false)
    private Instant validUntil;

    @Column(name = "is_approved", nullable = false)
    private boolean approved;

    @Column(name = "is_withdrawn", nullable = false)
    private boolean withdrawn;

    @Column(name = "withdrawal_reason")
    private String withdrawalReason;

    @Column(name = "version", nullable = false)
    private int version;

    @Column(name = "is_demonstration", nullable = false)
    private boolean demonstration;

    @Column(name = "created_at", nullable = false)
    private Instant createdAt;

    @Column(name = "updated_at", nullable = false)
    private Instant updatedAt;

    public IncidentKnowledgeRecord() {
    }

    public IncidentKnowledgeRecord(UUID id, UUID incidentId, String title,
                                  IncidentKnowledgeType knowledgeType, String summaryText,
                                  String detailedInstructions, String geographicScope,
                                  Double latitude, Double longitude, Double radiusMeters,
                                  String sourceOrganization, Instant observedAt, String verifiedBy,
                                  Instant validFrom, Instant validUntil, boolean approved) {
        this.id = id != null ? id : UUID.randomUUID();
        this.incidentId = incidentId;
        this.title = title;
        this.knowledgeType = knowledgeType;
        this.summaryText = summaryText;
        this.detailedInstructions = detailedInstructions;
        this.geographicScope = geographicScope != null ? geographicScope : "General Incident Area";
        this.latitude = latitude;
        this.longitude = longitude;
        this.radiusMeters = radiusMeters != null ? radiusMeters : 5000.0;
        this.sourceOrganization = sourceOrganization;
        this.observedAt = observedAt != null ? observedAt : Instant.now();
        this.verifiedBy = verifiedBy;
        this.validFrom = validFrom != null ? validFrom : Instant.now();
        this.validUntil = validUntil != null ? validUntil : Instant.now().plusSeconds(86400 * 3);
        this.approved = approved;
        this.withdrawn = false;
        this.version = 1;
        this.demonstration = false;
        this.createdAt = Instant.now();
        this.updatedAt = Instant.now();
    }

    public boolean isCurrentlyValid() {
        Instant now = Instant.now();
        return approved && !withdrawn && (now.isAfter(validFrom) || now.equals(validFrom)) && now.isBefore(validUntil);
    }

    // Getters and Setters
    public UUID getId() { return id; }
    public void setId(UUID id) { this.id = id; }

    public UUID getIncidentId() { return incidentId; }
    public void setIncidentId(UUID incidentId) { this.incidentId = incidentId; }

    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }

    public IncidentKnowledgeType getKnowledgeType() { return knowledgeType; }
    public void setKnowledgeType(IncidentKnowledgeType knowledgeType) { this.knowledgeType = knowledgeType; }

    public String getSummaryText() { return summaryText; }
    public void setSummaryText(String summaryText) { this.summaryText = summaryText; }

    public String getDetailedInstructions() { return detailedInstructions; }
    public void setDetailedInstructions(String detailedInstructions) { this.detailedInstructions = detailedInstructions; }

    public String getGeographicScope() { return geographicScope; }
    public void setGeographicScope(String geographicScope) { this.geographicScope = geographicScope; }

    public Double getLatitude() { return latitude; }
    public void setLatitude(Double latitude) { this.latitude = latitude; }

    public Double getLongitude() { return longitude; }
    public void setLongitude(Double longitude) { this.longitude = longitude; }

    public Double getRadiusMeters() { return radiusMeters; }
    public void setRadiusMeters(Double radiusMeters) { this.radiusMeters = radiusMeters; }

    public String getSourceOrganization() { return sourceOrganization; }
    public void setSourceOrganization(String sourceOrganization) { this.sourceOrganization = sourceOrganization; }

    public Instant getObservedAt() { return observedAt; }
    public void setObservedAt(Instant observedAt) { this.observedAt = observedAt; }

    public String getVerifiedBy() { return verifiedBy; }
    public void setVerifiedBy(String verifiedBy) { this.verifiedBy = verifiedBy; }

    public Instant getValidFrom() { return validFrom; }
    public void setValidFrom(Instant validFrom) { this.validFrom = validFrom; }

    public Instant getValidUntil() { return validUntil; }
    public void setValidUntil(Instant validUntil) { this.validUntil = validUntil; }

    public boolean isApproved() { return approved; }
    public void setApproved(boolean approved) { this.approved = approved; }

    public boolean isWithdrawn() { return withdrawn; }
    public void setWithdrawn(boolean withdrawn) { this.withdrawn = withdrawn; }

    public String getWithdrawalReason() { return withdrawalReason; }
    public void setWithdrawalReason(String withdrawalReason) { this.withdrawalReason = withdrawalReason; }

    public int getVersion() { return version; }
    public void setVersion(int version) { this.version = version; }

    public boolean isDemonstration() { return demonstration; }
    public void setDemonstration(boolean demonstration) { this.demonstration = demonstration; }

    public Instant getCreatedAt() { return createdAt; }
    public void setCreatedAt(Instant createdAt) { this.createdAt = createdAt; }

    public Instant getUpdatedAt() { return updatedAt; }
    public void setUpdatedAt(Instant updatedAt) { this.updatedAt = updatedAt; }
}
