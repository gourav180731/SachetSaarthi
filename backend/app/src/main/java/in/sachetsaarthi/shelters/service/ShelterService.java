package in.sachetsaarthi.shelters.service;

import in.sachetsaarthi.irs.domain.OperationalAuditEvent;
import in.sachetsaarthi.irs.repository.OperationalAuditEventRepository;
import in.sachetsaarthi.shelters.domain.EmergencyShelter;
import in.sachetsaarthi.shelters.domain.ShelterOccupancyLog;
import in.sachetsaarthi.shelters.domain.ShelterStatus;
import in.sachetsaarthi.shelters.repository.EmergencyShelterRepository;
import in.sachetsaarthi.shelters.repository.ShelterOccupancyLogRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.*;
import java.util.stream.Collectors;

@Service
public class ShelterService {

    private final EmergencyShelterRepository shelterRepository;
    private final ShelterOccupancyLogRepository occupancyLogRepository;
    private final OperationalAuditEventRepository auditRepository;

    public ShelterService(EmergencyShelterRepository shelterRepository,
                          ShelterOccupancyLogRepository occupancyLogRepository,
                          OperationalAuditEventRepository auditRepository) {
        this.shelterRepository = shelterRepository;
        this.occupancyLogRepository = occupancyLogRepository;
        this.auditRepository = auditRepository;
    }

    @Transactional
    public EmergencyShelter createShelter(EmergencyShelter shelter, String actor) {
        if (shelter.getId() == null) {
            shelter.setId(UUID.randomUUID());
        }
        if (shelter.getShelterCode() == null || shelter.getShelterCode().isBlank()) {
            shelter.setShelterCode("SHELTER-" + System.currentTimeMillis() % 100000);
        }
        shelter.setCreatedAt(Instant.now());
        shelter.setUpdatedAt(Instant.now());
        shelter.setLastVerifiedAt(Instant.now());
        if (shelter.getVerifiedBy() == null) {
            shelter.setVerifiedBy(actor);
        }

        EmergencyShelter saved = shelterRepository.save(shelter);
        recordAudit("SHELTER_CREATED", actor, "Shelter registered: " + saved.getName() + " (Capacity: " + saved.getDesignatedCapacity() + ")");
        return saved;
    }

    @Transactional(readOnly = true)
    public List<EmergencyShelter> listShelters() {
        return shelterRepository.findAll();
    }

    @Transactional(readOnly = true)
    public Optional<EmergencyShelter> getShelter(UUID id) {
        return shelterRepository.findById(id);
    }

    @Transactional(readOnly = true)
    public List<EmergencyShelter> findNearbyShelters(double lat, double lon, double maxDistanceKm) {
        return shelterRepository.findAll().stream()
                .filter(s -> s.getStatus() == ShelterStatus.ACTIVE || s.getStatus() == ShelterStatus.NEAR_CAPACITY)
                .filter(s -> s.getAvailableCapacity() > 0)
                .filter(s -> haversineDistanceKm(lat, lon, s.getLatitude(), s.getLongitude()) <= maxDistanceKm)
                .sorted(Comparator.comparingDouble(s -> haversineDistanceKm(lat, lon, s.getLatitude(), s.getLongitude())))
                .collect(Collectors.toList());
    }

    @Transactional
    public EmergencyShelter updateOccupancy(UUID shelterId, int changeAmount, String reason, String verifiedBy) {
        EmergencyShelter shelter = shelterRepository.findById(shelterId)
                .orElseThrow(() -> new IllegalArgumentException("Shelter not found: " + shelterId));

        int previousOccupancy = shelter.getCurrentOccupancy();
        int newOccupancy = previousOccupancy + changeAmount;

        if (newOccupancy < 0) {
            throw new IllegalArgumentException("Occupancy cannot become negative. Attempted: " + newOccupancy);
        }

        shelter.setCurrentOccupancy(newOccupancy);
        shelter.setLastVerifiedAt(Instant.now());
        shelter.setVerifiedBy(verifiedBy);
        shelter.setUpdatedAt(Instant.now());

        // Update status based on designated capacity
        if (newOccupancy >= shelter.getDesignatedCapacity()) {
            shelter.setStatus(ShelterStatus.FULL);
        } else if ((double) newOccupancy / shelter.getDesignatedCapacity() >= 0.85) {
            shelter.setStatus(ShelterStatus.NEAR_CAPACITY);
        } else if (shelter.getStatus() == ShelterStatus.FULL || shelter.getStatus() == ShelterStatus.NEAR_CAPACITY) {
            shelter.setStatus(ShelterStatus.ACTIVE);
        }

        EmergencyShelter saved = shelterRepository.save(shelter);

        // Record occupancy change log
        ShelterOccupancyLog log = new ShelterOccupancyLog(
                UUID.randomUUID(), shelterId, previousOccupancy, newOccupancy, changeAmount, reason, verifiedBy
        );
        occupancyLogRepository.save(log);

        recordAudit("SHELTER_OCCUPANCY_UPDATED", verifiedBy,
                "Occupancy changed for " + shelter.getName() + " from " + previousOccupancy + " to " + newOccupancy + " (Reason: " + reason + ")");
        return saved;
    }

    @Transactional
    public EmergencyShelter updateShelterStatus(UUID shelterId, ShelterStatus newStatus, String reason, String verifiedBy) {
        EmergencyShelter shelter = shelterRepository.findById(shelterId)
                .orElseThrow(() -> new IllegalArgumentException("Shelter not found: " + shelterId));

        shelter.setStatus(newStatus);
        shelter.setLastVerifiedAt(Instant.now());
        shelter.setVerifiedBy(verifiedBy);
        shelter.setUpdatedAt(Instant.now());

        EmergencyShelter saved = shelterRepository.save(shelter);
        recordAudit("SHELTER_STATUS_CHANGED", verifiedBy,
                "Status for " + shelter.getName() + " changed to " + newStatus + ". Reason: " + reason);
        return saved;
    }

    @Transactional(readOnly = true)
    public List<ShelterOccupancyLog> getOccupancyHistory(UUID shelterId) {
        return occupancyLogRepository.findByShelterIdOrderByRecordedAtDesc(shelterId);
    }

    private double haversineDistanceKm(double lat1, double lon1, double lat2, double lon2) {
        final int R = 6371; // Earth radius in km
        double latDistance = Math.toRadians(lat2 - lat1);
        double lonDistance = Math.toRadians(lon2 - lon1);
        double a = Math.sin(latDistance / 2) * Math.sin(latDistance / 2)
                + Math.cos(Math.toRadians(lat1)) * Math.cos(Math.toRadians(lat2))
                * Math.sin(lonDistance / 2) * Math.sin(lonDistance / 2);
        double c = 2 * Math.atan2(Math.sqrt(a), Math.sqrt(1 - a));
        return R * c;
    }

    private void recordAudit(String action, String actor, String details) {
        OperationalAuditEvent event = new OperationalAuditEvent(
                UUID.randomUUID(), null, "SHELTERS", action,
                actor != null ? actor : "SYSTEM", "FACILITIES",
                "EmergencyShelter", null, details, "127.0.0.1"
        );
        auditRepository.save(event);
    }
}
