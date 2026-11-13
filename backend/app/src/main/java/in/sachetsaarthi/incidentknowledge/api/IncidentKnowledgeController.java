package in.sachetsaarthi.incidentknowledge.api;

import in.sachetsaarthi.incidentknowledge.domain.*;
import in.sachetsaarthi.incidentknowledge.service.IncidentKnowledgeService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.Instant;
import java.util.List;
import java.util.Map;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/incident-knowledge")
@CrossOrigin(origins = "*")
public class IncidentKnowledgeController {

    private final IncidentKnowledgeService knowledgeService;

    public IncidentKnowledgeController(IncidentKnowledgeService knowledgeService) {
        this.knowledgeService = knowledgeService;
    }

    @GetMapping("/active")
    public ResponseEntity<List<IncidentKnowledgeRecord>> getActiveKnowledge(@RequestParam(required = false) UUID incidentId) {
        if (incidentId != null) {
            return ResponseEntity.ok(knowledgeService.getActiveKnowledgeForIncident(incidentId));
        }
        return ResponseEntity.ok(knowledgeService.getAllActiveKnowledge());
    }

    @GetMapping
    public ResponseEntity<List<IncidentKnowledgeRecord>> listAllKnowledge(@RequestParam(required = false) UUID incidentId) {
        return ResponseEntity.ok(knowledgeService.listAllKnowledge(incidentId));
    }

    @PostMapping
    public ResponseEntity<IncidentKnowledgeRecord> createKnowledge(@RequestBody CreateKnowledgeRequest request) {
        IncidentKnowledgeRecord record = knowledgeService.createKnowledge(
                request.incidentId(),
                request.title(),
                request.type() != null ? request.type() : IncidentKnowledgeType.FACILITY_STATUS,
                request.summary(),
                request.instructions(),
                request.geographicScope(),
                request.latitude(),
                request.longitude(),
                request.radiusMeters(),
                request.sourceOrg(),
                request.verifiedBy() != null ? request.verifiedBy() : "SITUATION_UNIT",
                request.validFrom() != null ? request.validFrom() : Instant.now(),
                request.validUntil() != null ? request.validUntil() : Instant.now().plusSeconds(86400 * 2),
                request.approved() != null ? request.approved() : true
        );
        return ResponseEntity.status(HttpStatus.CREATED).body(record);
    }

    @PostMapping("/{id}/withdraw")
    public ResponseEntity<IncidentKnowledgeRecord> withdrawKnowledge(
            @PathVariable UUID id,
            @RequestBody Map<String, String> payload) {
        String reason = payload.getOrDefault("reason", "Condition no longer valid");
        String actor = payload.getOrDefault("actor", "OPERATOR");
        return ResponseEntity.ok(knowledgeService.withdrawKnowledge(id, reason, actor));
    }

    @GetMapping("/reports")
    public ResponseEntity<List<FieldReport>> listReports(
            @RequestParam(required = false) UUID incidentId,
            @RequestParam(required = false) FieldReportStatus status) {
        return ResponseEntity.ok(knowledgeService.listFieldReports(incidentId, status));
    }

    @PostMapping("/reports")
    public ResponseEntity<FieldReport> submitReport(@RequestBody SubmitReportRequest request) {
        FieldReport report = knowledgeService.submitFieldReport(
                request.incidentId(),
                request.reporterName(),
                request.reporterRole() != null ? request.reporterRole() : "FIELD_PERSONNEL",
                request.reporterPhone(),
                request.reportType() != null ? request.reportType() : FieldReportType.GENERAL_OBSERVATION,
                request.locationText(),
                request.latitude(),
                request.longitude(),
                request.observations()
        );
        return ResponseEntity.status(HttpStatus.CREATED).body(report);
    }

    @PostMapping("/reports/{id}/verify")
    public ResponseEntity<FieldReport> verifyReport(
            @PathVariable UUID id,
            @RequestBody VerifyReportRequest request) {
        FieldReport report = knowledgeService.verifyFieldReport(
                id,
                request.verifiedBy() != null ? request.verifiedBy() : "SITUATION_UNIT_LEADER",
                request.notes(),
                request.promoteToKnowledge() != null ? request.promoteToKnowledge() : true
        );
        return ResponseEntity.ok(report);
    }

    @PostMapping("/reports/{id}/reject")
    public ResponseEntity<FieldReport> rejectReport(
            @PathVariable UUID id,
            @RequestBody Map<String, String> payload) {
        String verifiedBy = payload.getOrDefault("verifiedBy", "SITUATION_UNIT_LEADER");
        String notes = payload.getOrDefault("notes", "Unverified or inaccurate report");
        return ResponseEntity.ok(knowledgeService.rejectFieldReport(id, verifiedBy, notes));
    }

    public record CreateKnowledgeRequest(
            UUID incidentId,
            String title,
            IncidentKnowledgeType type,
            String summary,
            String instructions,
            String geographicScope,
            Double latitude,
            Double longitude,
            Double radiusMeters,
            String sourceOrg,
            String verifiedBy,
            Instant validFrom,
            Instant validUntil,
            Boolean approved
    ) {}

    public record SubmitReportRequest(
            UUID incidentId,
            String reporterName,
            String reporterRole,
            String reporterPhone,
            FieldReportType reportType,
            String locationText,
            Double latitude,
            Double longitude,
            String observations
    ) {}

    public record VerifyReportRequest(
            String verifiedBy,
            String notes,
            Boolean promoteToKnowledge
    ) {}
}
