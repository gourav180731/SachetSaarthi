package in.sachetsaarthi.cases.api;

import in.sachetsaarthi.cases.domain.*;
import in.sachetsaarthi.cases.service.RescueCaseService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/cases")
@CrossOrigin(origins = "*")
public class RescueCaseController {

    private final RescueCaseService caseService;

    public RescueCaseController(RescueCaseService caseService) {
        this.caseService = caseService;
    }

    @GetMapping
    public ResponseEntity<List<RescueCase>> listCases(
            @RequestParam(required = false) UUID incidentId,
            @RequestParam(required = false) CaseStatus status,
            @RequestParam(required = false) CasePriority priority) {
        return ResponseEntity.ok(caseService.listCases(incidentId, status, priority));
    }

    @GetMapping("/{id}")
    public ResponseEntity<RescueCase> getCaseById(@PathVariable UUID id) {
        return caseService.getCase(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @GetMapping("/number/{caseNumber}")
    public ResponseEntity<RescueCase> getCaseByNumber(@PathVariable String caseNumber) {
        return caseService.getCaseByNumber(caseNumber)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @PostMapping("/distress")
    public ResponseEntity<RescueCase> reportDistress(@RequestBody DistressReportRequest request) {
        RescueCase c = new RescueCase();
        c.setId(UUID.randomUUID());
        c.setIncidentId(request.incidentId());
        c.setChannel(request.channel() != null ? request.channel() : CaseChannel.TEXT_ASSISTANT);
        c.setCategory(request.category() != null ? request.category() : CaseCategory.OTHER);
        c.setPriority(request.priority());
        c.setCitizenName(request.citizenName());
        c.setCitizenPhoneMasked(request.citizenPhone());
        c.setLocationLatitude(request.latitude());
        c.setLocationLongitude(request.longitude());
        c.setLocationDescription(request.locationDescription());
        c.setLandmark(request.landmark());
        c.setAdminArea(request.adminArea());
        c.setAffectedPeopleCount(request.affectedPeopleCount() != null ? request.affectedPeopleCount() : 1);
        c.setVulnerablePeopleDetails(request.vulnerablePeopleDetails());
        c.setSituationDescription(request.situationDescription());
        c.setConversationSessionId(request.conversationSessionId());

        String actor = request.citizenName() != null ? request.citizenName() : "CITIZEN";
        RescueCase saved = caseService.reportDistress(c, actor);
        return ResponseEntity.status(HttpStatus.CREATED).body(saved);
    }

    @PutMapping("/{id}/status")
    public ResponseEntity<RescueCase> updateStatus(
            @PathVariable UUID id,
            @RequestBody StatusUpdateRequest request) {
        RescueCase updated = caseService.transitionStatus(
                id,
                request.status(),
                request.actorName() != null ? request.actorName() : "SYSTEM",
                request.actorRole() != null ? request.actorRole() : "OPERATOR",
                request.comments() != null ? request.comments() : "Status updated"
        );
        return ResponseEntity.ok(updated);
    }

    @PostMapping("/{id}/assign")
    public ResponseEntity<RescueCase> assignTeam(
            @PathVariable UUID id,
            @RequestBody AssignTeamRequest request) {
        RescueCase updated = caseService.assignTeam(
                id,
                request.teamName(),
                request.leadOfficer(),
                request.contactPhone(),
                request.actorName() != null ? request.actorName() : "OPERATIONS"
        );
        return ResponseEntity.ok(updated);
    }

    @PostMapping("/{id}/dispatch")
    public ResponseEntity<CaseDispatchRecord> recordDispatch(
            @PathVariable UUID id,
            @RequestBody DispatchRequest request) {
        CaseDispatchRecord record = caseService.recordDispatch(
                id,
                request.incidentId(),
                request.teamName(),
                request.leadOfficerName(),
                request.contactPhone(),
                request.equipmentDeployed(),
                request.authorizedBy() != null ? request.authorizedBy() : "OPERATIONS_CHIEF",
                request.notes()
        );
        return ResponseEntity.status(HttpStatus.CREATED).body(record);
    }

    @PostMapping("/{id}/arrival")
    public ResponseEntity<RescueCase> recordArrival(
            @PathVariable UUID id,
            @RequestBody Map<String, String> payload) {
        String actor = payload.getOrDefault("actorName", "FIELD_LEAD");
        String notes = payload.get("notes");
        return ResponseEntity.ok(caseService.recordArrival(id, actor, notes));
    }

    @PostMapping("/{id}/resolve")
    public ResponseEntity<RescueCase> resolveCase(
            @PathVariable UUID id,
            @RequestBody Map<String, String> payload) {
        String outcome = payload.getOrDefault("outcome", "Assistance provided successfully.");
        String actor = payload.getOrDefault("actorName", "OPERATIONS_CHIEF");
        return ResponseEntity.ok(caseService.resolveCase(id, outcome, actor));
    }

    @GetMapping("/{id}/history")
    public ResponseEntity<List<CaseStatusHistory>> getCaseHistory(@PathVariable UUID id) {
        return ResponseEntity.ok(caseService.getCaseHistory(id));
    }

    @GetMapping("/{id}/dispatches")
    public ResponseEntity<List<CaseDispatchRecord>> getCaseDispatches(@PathVariable UUID id) {
        return ResponseEntity.ok(caseService.getCaseDispatches(id));
    }

    public record DistressReportRequest(
            UUID incidentId,
            CaseChannel channel,
            CaseCategory category,
            CasePriority priority,
            String citizenName,
            String citizenPhone,
            Double latitude,
            Double longitude,
            String locationDescription,
            String landmark,
            String adminArea,
            Integer affectedPeopleCount,
            String vulnerablePeopleDetails,
            String situationDescription,
            String conversationSessionId
    ) {}

    public record StatusUpdateRequest(
            CaseStatus status,
            String actorName,
            String actorRole,
            String comments
    ) {}

    public record AssignTeamRequest(
            String teamName,
            String leadOfficer,
            String contactPhone,
            String actorName
    ) {}

    public record DispatchRequest(
            UUID incidentId,
            String teamName,
            String leadOfficerName,
            String contactPhone,
            String equipmentDeployed,
            String authorizedBy,
            String notes
    ) {}
}
