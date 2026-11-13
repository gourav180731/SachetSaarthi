package in.sachetsaarthi.cases.domain;

import jakarta.persistence.*;
import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "rescue_cases")
public class RescueCase {

    @Id
    private UUID id;

    @Column(name = "case_number", nullable = false, unique = true, length = 64)
    private String caseNumber;

    @Column(name = "incident_id")
    private UUID incidentId;

    @Column(name = "conversation_id")
    private UUID conversationId;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 32)
    private CaseChannel channel;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 64)
    private CaseCategory category;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 32)
    private CasePriority priority;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 32)
    private CaseStatus status;

    @Column(name = "citizen_name_redacted", length = 128)
    private String citizenNameRedacted;

    @Column(name = "citizen_phone_masked", length = 32)
    private String citizenPhoneMasked;

    @Column(nullable = false, columnDefinition = "TEXT")
    private String description;

    @Column(name = "affected_people_count")
    private int affectedPeopleCount;

    @Column(name = "vulnerable_people_details", columnDefinition = "TEXT")
    private String vulnerablePeopleDetails;

    @Column
    private Double latitude;

    @Column
    private Double longitude;

    @Column(name = "location_address", nullable = false, columnDefinition = "TEXT")
    private String locationAddress;

    @Column(name = "location_source", length = 32)
    private String locationSource;

    @Column(name = "assigned_team_name", length = 128)
    private String assignedTeamName;

    @Column(name = "assigned_lead_officer", length = 128)
    private String assignedLeadOfficer;

    @Column(name = "assigned_contact_phone", length = 32)
    private String assignedContactPhone;

    @Column(name = "reported_at", nullable = false)
    private Instant reportedAt;

    @Column(name = "acknowledged_at")
    private Instant acknowledgedAt;

    @Column(name = "verified_at")
    private Instant verifiedAt;

    @Column(name = "dispatched_at")
    private Instant dispatchedAt;

    @Column(name = "arrived_at")
    private Instant arrivedAt;

    @Column(name = "assistance_provided_at")
    private Instant assistanceProvidedAt;

    @Column(name = "resolved_at")
    private Instant resolvedAt;

    @Column(name = "final_outcome", columnDefinition = "TEXT")
    private String finalOutcome;

    @Column(name = "failure_reason", columnDefinition = "TEXT")
    private String failureReason;

    @Column(name = "is_demonstration", nullable = false)
    private boolean isDemonstration;

    @Column(name = "created_at", nullable = false)
    private Instant createdAt;

    @Column(name = "updated_at", nullable = false)
    private Instant updatedAt;

    public RescueCase() {
        this.id = UUID.randomUUID();
        this.channel = CaseChannel.TEXT_ASSISTANT;
        this.priority = CasePriority.HIGH;
        this.status = CaseStatus.RECEIVED;
        this.affectedPeopleCount = 1;
        this.locationSource = "CITIZEN_REPORT";
        this.reportedAt = Instant.now();
        this.isDemonstration = false;
        this.createdAt = Instant.now();
        this.updatedAt = Instant.now();
    }

    public RescueCase(UUID id, String caseNumber, UUID incidentId, UUID conversationId,
                      CaseChannel channel, CaseCategory category, CasePriority priority,
                      CaseStatus status, String citizenNameRedacted, String citizenPhoneMasked,
                      String description, int affectedPeopleCount, String vulnerablePeopleDetails,
                      Double latitude, Double longitude, String locationAddress, String locationSource,
                      boolean isDemonstration) {
        this.id = id != null ? id : UUID.randomUUID();
        this.caseNumber = caseNumber;
        this.incidentId = incidentId;
        this.conversationId = conversationId;
        this.channel = channel != null ? channel : CaseChannel.TEXT_ASSISTANT;
        this.category = category;
        this.priority = priority != null ? priority : CasePriority.HIGH;
        this.status = status != null ? status : CaseStatus.RECEIVED;
        this.citizenNameRedacted = citizenNameRedacted;
        this.citizenPhoneMasked = citizenPhoneMasked;
        this.description = description;
        this.affectedPeopleCount = affectedPeopleCount > 0 ? affectedPeopleCount : 1;
        this.vulnerablePeopleDetails = vulnerablePeopleDetails;
        this.latitude = latitude;
        this.longitude = longitude;
        this.locationAddress = locationAddress;
        this.locationSource = locationSource != null ? locationSource : "CITIZEN_REPORT";
        this.reportedAt = Instant.now();
        this.isDemonstration = isDemonstration;
        this.createdAt = Instant.now();
        this.updatedAt = Instant.now();
    }

    public UUID getId() { return id; }
    public void setId(UUID id) { this.id = id; }

    public String getCaseNumber() { return caseNumber; }
    public void setCaseNumber(String caseNumber) { this.caseNumber = caseNumber; }

    public UUID getIncidentId() { return incidentId; }
    public void setIncidentId(UUID incidentId) { this.incidentId = incidentId; }

    public UUID getConversationId() { return conversationId; }
    public void setConversationId(UUID conversationId) { this.conversationId = conversationId; }

    public CaseChannel getChannel() { return channel; }
    public void setChannel(CaseChannel channel) { this.channel = channel; }

    public CaseCategory getCategory() { return category; }
    public void setCategory(CaseCategory category) { this.category = category; }

    public CasePriority getPriority() { return priority; }
    public void setPriority(CasePriority priority) { this.priority = priority; }

    public CaseStatus getStatus() { return status; }
    public void setStatus(CaseStatus status) { this.status = status; }

    public String getCitizenNameRedacted() { return citizenNameRedacted; }
    public void setCitizenNameRedacted(String citizenNameRedacted) { this.citizenNameRedacted = citizenNameRedacted; }

    public String getCitizenPhoneMasked() { return citizenPhoneMasked; }
    public void setCitizenPhoneMasked(String citizenPhoneMasked) { this.citizenPhoneMasked = citizenPhoneMasked; }

    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }

    public int getAffectedPeopleCount() { return affectedPeopleCount; }
    public void setAffectedPeopleCount(int affectedPeopleCount) { this.affectedPeopleCount = affectedPeopleCount; }

    public String getVulnerablePeopleDetails() { return vulnerablePeopleDetails; }
    public void setVulnerablePeopleDetails(String vulnerablePeopleDetails) { this.vulnerablePeopleDetails = vulnerablePeopleDetails; }

    public Double getLatitude() { return latitude; }
    public void setLatitude(Double latitude) { this.latitude = latitude; }

    public Double getLongitude() { return longitude; }
    public void setLongitude(Double longitude) { this.longitude = longitude; }

    public String getLocationAddress() { return locationAddress; }
    public void setLocationAddress(String locationAddress) { this.locationAddress = locationAddress; }

    public String getLocationSource() { return locationSource; }
    public void setLocationSource(String locationSource) { this.locationSource = locationSource; }

    public String getAssignedTeamName() { return assignedTeamName; }
    public void setAssignedTeamName(String assignedTeamName) { this.assignedTeamName = assignedTeamName; }

    public String getAssignedLeadOfficer() { return assignedLeadOfficer; }
    public void setAssignedLeadOfficer(String assignedLeadOfficer) { this.assignedLeadOfficer = assignedLeadOfficer; }

    public String getAssignedContactPhone() { return assignedContactPhone; }
    public void setAssignedContactPhone(String assignedContactPhone) { this.assignedContactPhone = assignedContactPhone; }

    public Instant getReportedAt() { return reportedAt; }
    public void setReportedAt(Instant reportedAt) { this.reportedAt = reportedAt; }

    public Instant getAcknowledgedAt() { return acknowledgedAt; }
    public void setAcknowledgedAt(Instant acknowledgedAt) { this.acknowledgedAt = acknowledgedAt; }

    public Instant getVerifiedAt() { return verifiedAt; }
    public void setVerifiedAt(Instant verifiedAt) { this.verifiedAt = verifiedAt; }

    public Instant getDispatchedAt() { return dispatchedAt; }
    public void setDispatchedAt(Instant dispatchedAt) { this.dispatchedAt = dispatchedAt; }

    public Instant getArrivedAt() { return arrivedAt; }
    public void setArrivedAt(Instant arrivedAt) { this.arrivedAt = arrivedAt; }

    public Instant getAssistanceProvidedAt() { return assistanceProvidedAt; }
    public void setAssistanceProvidedAt(Instant assistanceProvidedAt) { this.assistanceProvidedAt = assistanceProvidedAt; }

    public Instant getResolvedAt() { return resolvedAt; }
    public void setResolvedAt(Instant resolvedAt) { this.resolvedAt = resolvedAt; }

    public String getFinalOutcome() { return finalOutcome; }
    public void setFinalOutcome(String finalOutcome) { this.finalOutcome = finalOutcome; }

    public String getFailureReason() { return failureReason; }
    public void setFailureReason(String failureReason) { this.failureReason = failureReason; }

    public boolean isDemonstration() { return isDemonstration; }
    public void setDemonstration(boolean demonstration) { isDemonstration = demonstration; }

    public Instant getCreatedAt() { return createdAt; }
    public void setCreatedAt(Instant createdAt) { this.createdAt = createdAt; }

    public Instant getUpdatedAt() { return updatedAt; }
    public void setUpdatedAt(Instant updatedAt) { this.updatedAt = updatedAt; }

    // Aliases for multi-channel intake flexibility
    public String getCitizenName() { return citizenNameRedacted; }
    public void setCitizenName(String name) { this.citizenNameRedacted = name; }

    public Double getLocationLatitude() { return latitude; }
    public void setLocationLatitude(Double lat) { this.latitude = lat; }

    public Double getLocationLongitude() { return longitude; }
    public void setLocationLongitude(Double lon) { this.longitude = lon; }

    public String getLocationDescription() { return locationAddress; }
    public void setLocationDescription(String desc) { this.locationAddress = desc; }

    public String getSituationDescription() { return description; }
    public void setSituationDescription(String desc) { this.description = desc; }

    public String getLandmark() { return ""; }
    public void setLandmark(String lm) {
        if (lm != null && !lm.isBlank()) {
            this.locationAddress = (this.locationAddress != null ? this.locationAddress + " (Near: " + lm + ")" : lm);
        }
    }

    public String getAdminArea() { return ""; }
    public void setAdminArea(String area) {
        if (area != null && !area.isBlank()) {
            this.locationAddress = (this.locationAddress != null ? this.locationAddress + ", " + area : area);
        }
    }

    public void setConversationSessionId(String convId) {
        if (convId != null && !convId.isBlank()) {
            try {
                this.conversationId = UUID.fromString(convId);
            } catch (Exception ignored) {}
        }
    }
}
