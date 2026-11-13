package in.sachetsaarthi.shelters.domain;

import jakarta.persistence.*;
import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "shelter_occupancy_logs")
public class ShelterOccupancyLog {

    @Id
    private UUID id;

    @Column(name = "shelter_id", nullable = false)
    private UUID shelterId;

    @Column(name = "previous_occupancy", nullable = false)
    private int previousOccupancy;

    @Column(name = "new_occupancy", nullable = false)
    private int newOccupancy;

    @Column(name = "occupancy_change", nullable = false)
    private int occupancyChange;

    @Column(length = 255)
    private String reason;

    @Column(name = "verified_by", nullable = false)
    private String verifiedBy;

    @Column(name = "recorded_at", nullable = false)
    private Instant recordedAt;

    public ShelterOccupancyLog() {
        this.id = UUID.randomUUID();
        this.recordedAt = Instant.now();
    }

    public ShelterOccupancyLog(UUID id, UUID shelterId, int previousOccupancy, int newOccupancy,
                               int occupancyChange, String reason, String verifiedBy) {
        this.id = id != null ? id : UUID.randomUUID();
        this.shelterId = shelterId;
        this.previousOccupancy = previousOccupancy;
        this.newOccupancy = newOccupancy;
        this.occupancyChange = occupancyChange;
        this.reason = reason;
        this.verifiedBy = verifiedBy;
        this.recordedAt = Instant.now();
    }

    public UUID getId() { return id; }
    public void setId(UUID id) { this.id = id; }

    public UUID getShelterId() { return shelterId; }
    public void setShelterId(UUID shelterId) { this.shelterId = shelterId; }

    public int getPreviousOccupancy() { return previousOccupancy; }
    public void setPreviousOccupancy(int previousOccupancy) { this.previousOccupancy = previousOccupancy; }

    public int getNewOccupancy() { return newOccupancy; }
    public void setNewOccupancy(int newOccupancy) { this.newOccupancy = newOccupancy; }

    public int getOccupancyChange() { return occupancyChange; }
    public void setOccupancyChange(int occupancyChange) { this.occupancyChange = occupancyChange; }

    public String getReason() { return reason; }
    public void setReason(String reason) { this.reason = reason; }

    public String getVerifiedBy() { return verifiedBy; }
    public void setVerifiedBy(String verifiedBy) { this.verifiedBy = verifiedBy; }

    public Instant getRecordedAt() { return recordedAt; }
    public void setRecordedAt(Instant recordedAt) { this.recordedAt = recordedAt; }
}
