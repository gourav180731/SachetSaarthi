package in.sachetsaarthi.irs.api;

import in.sachetsaarthi.irs.domain.Incident;
import in.sachetsaarthi.irs.service.IncidentService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/incidents")
@CrossOrigin(origins = "*")
public class IncidentController {

    private final IncidentService incidentService;

    public IncidentController(IncidentService incidentService) {
        this.incidentService = incidentService;
    }

    @GetMapping
    public ResponseEntity<List<Incident>> listIncidents(@RequestParam(required = false) Boolean activeOnly) {
        if (Boolean.TRUE.equals(activeOnly)) {
            return ResponseEntity.ok(incidentService.listActiveIncidents());
        }
        return ResponseEntity.ok(incidentService.listAllIncidents());
    }

    @GetMapping("/active")
    public ResponseEntity<List<Incident>> listActiveIncidents() {
        return ResponseEntity.ok(incidentService.listActiveIncidents());
    }

    @GetMapping("/{id}")
    public ResponseEntity<Incident> getIncident(@PathVariable UUID id) {
        return incidentService.getIncident(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @PostMapping
    public ResponseEntity<Incident> createIncident(
            @Valid @RequestBody Incident incident,
            @RequestHeader(value = "X-Operator-Name", defaultValue = "Administrator") String operatorName) {
        Incident created = incidentService.createIncident(incident, operatorName);
        return ResponseEntity.status(HttpStatus.CREATED).body(created);
    }

    @PutMapping("/{id}")
    public ResponseEntity<Incident> updateIncident(
            @PathVariable UUID id,
            @Valid @RequestBody Incident incident,
            @RequestHeader(value = "X-Operator-Name", defaultValue = "Administrator") String operatorName) {
        Incident updated = incidentService.updateIncident(id, incident, operatorName);
        return ResponseEntity.ok(updated);
    }

    @PostMapping("/{id}/activate-irt")
    public ResponseEntity<Incident> activateIrt(
            @PathVariable UUID id,
            @RequestBody(required = false) Map<String, String> payload,
            @RequestHeader(value = "X-Operator-Name", defaultValue = "Administrator") String operatorName) {
        String icName = payload != null ? payload.get("incidentCommanderName") : null;
        Incident updated = incidentService.activateIrt(id, icName, operatorName);
        return ResponseEntity.ok(updated);
    }

    @PostMapping("/{id}/close")
    public ResponseEntity<Incident> closeIncident(
            @PathVariable UUID id,
            @RequestBody(required = false) Map<String, String> payload,
            @RequestHeader(value = "X-Operator-Name", defaultValue = "Administrator") String operatorName) {
        String reason = payload != null ? payload.getOrDefault("reason", "Operations completed") : "Operations completed";
        Incident updated = incidentService.closeIncident(id, operatorName, reason);
        return ResponseEntity.ok(updated);
    }
}
