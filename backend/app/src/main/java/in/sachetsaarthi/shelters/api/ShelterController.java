package in.sachetsaarthi.shelters.api;

import in.sachetsaarthi.shelters.domain.EmergencyShelter;
import in.sachetsaarthi.shelters.domain.ShelterOccupancyLog;
import in.sachetsaarthi.shelters.domain.ShelterStatus;
import in.sachetsaarthi.shelters.service.ShelterService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/shelters")
@CrossOrigin(origins = "*")
public class ShelterController {

    private final ShelterService shelterService;

    public ShelterController(ShelterService shelterService) {
        this.shelterService = shelterService;
    }

    @GetMapping
    public ResponseEntity<List<EmergencyShelter>> listShelters() {
        return ResponseEntity.ok(shelterService.listShelters());
    }

    @GetMapping("/nearby")
    public ResponseEntity<List<EmergencyShelter>> findNearby(
            @RequestParam double lat,
            @RequestParam double lon,
            @RequestParam(defaultValue = "15.0") double radiusKm) {
        return ResponseEntity.ok(shelterService.findNearbyShelters(lat, lon, radiusKm));
    }

    @GetMapping("/{id}")
    public ResponseEntity<EmergencyShelter> getShelter(@PathVariable UUID id) {
        return shelterService.getShelter(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @GetMapping("/{id}/occupancy-history")
    public ResponseEntity<List<ShelterOccupancyLog>> getOccupancyHistory(@PathVariable UUID id) {
        return ResponseEntity.ok(shelterService.getOccupancyHistory(id));
    }

    @PostMapping
    public ResponseEntity<EmergencyShelter> createShelter(
            @Valid @RequestBody EmergencyShelter shelter,
            @RequestHeader(value = "X-Operator-Name", defaultValue = "Administrator") String operatorName) {
        EmergencyShelter created = shelterService.createShelter(shelter, operatorName);
        return ResponseEntity.status(HttpStatus.CREATED).body(created);
    }

    @PostMapping("/{id}/occupancy")
    public ResponseEntity<EmergencyShelter> updateOccupancy(
            @PathVariable UUID id,
            @RequestBody Map<String, Object> payload,
            @RequestHeader(value = "X-Operator-Name", defaultValue = "Shelter Officer") String operatorName) {

        int delta = ((Number) payload.getOrDefault("changeAmount", 0)).intValue();
        String reason = (String) payload.getOrDefault("reason", "Regular occupancy count update");
        String verifiedBy = (String) payload.getOrDefault("verifiedBy", operatorName);

        EmergencyShelter updated = shelterService.updateOccupancy(id, delta, reason, verifiedBy);
        return ResponseEntity.ok(updated);
    }

    @PutMapping("/{id}/status")
    public ResponseEntity<EmergencyShelter> updateStatus(
            @PathVariable UUID id,
            @RequestBody Map<String, String> payload,
            @RequestHeader(value = "X-Operator-Name", defaultValue = "Shelter Officer") String operatorName) {

        String statusStr = payload.get("status");
        if (statusStr == null) {
            return ResponseEntity.badRequest().build();
        }
        ShelterStatus newStatus = ShelterStatus.valueOf(statusStr);
        String reason = payload.getOrDefault("reason", "Operational update");
        String verifiedBy = payload.getOrDefault("verifiedBy", operatorName);

        EmergencyShelter updated = shelterService.updateShelterStatus(id, newStatus, reason, verifiedBy);
        return ResponseEntity.ok(updated);
    }
}
