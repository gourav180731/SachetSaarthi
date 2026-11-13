package in.sachetsaarthi.irs.api;

import in.sachetsaarthi.irs.domain.*;
import in.sachetsaarthi.irs.service.IrsOrganizationService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/irs")
@CrossOrigin(origins = "*")
public class IrsController {

    private final IrsOrganizationService irsService;

    public IrsController(IrsOrganizationService irsService) {
        this.irsService = irsService;
    }

    // Administrative Units
    @GetMapping("/admin-units")
    public ResponseEntity<List<AdministrativeUnit>> listAdministrativeUnits() {
        return ResponseEntity.ok(irsService.listAdministrativeUnits());
    }

    @PostMapping("/admin-units")
    public ResponseEntity<AdministrativeUnit> createAdministrativeUnit(
            @Valid @RequestBody AdministrativeUnit unit,
            @RequestHeader(value = "X-Operator-Name", defaultValue = "Administrator") String operatorName) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(irsService.createAdministrativeUnit(unit, operatorName));
    }

    // Roles
    @GetMapping("/roles")
    public ResponseEntity<List<IrsRoleDefinition>> listRoles() {
        return ResponseEntity.ok(irsService.listActiveRoles());
    }

    // Personnel
    @GetMapping("/personnel")
    public ResponseEntity<List<IrsPersonnel>> listPersonnel() {
        return ResponseEntity.ok(irsService.listPersonnel());
    }

    @PostMapping("/personnel")
    public ResponseEntity<IrsPersonnel> registerPersonnel(
            @Valid @RequestBody IrsPersonnel personnel,
            @RequestHeader(value = "X-Operator-Name", defaultValue = "Administrator") String operatorName) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(irsService.registerPersonnel(personnel, operatorName));
    }

    // Assignments
    @GetMapping("/incidents/{incidentId}/assignments")
    public ResponseEntity<List<IncidentIrsAssignment>> getIncidentAssignments(
            @PathVariable UUID incidentId,
            @RequestParam(required = false, defaultValue = "true") boolean activeOnly) {
        if (activeOnly) {
            return ResponseEntity.ok(irsService.getActiveIncidentAssignments(incidentId));
        }
        return ResponseEntity.ok(irsService.getIncidentAssignments(incidentId));
    }

    @PostMapping("/incidents/{incidentId}/assignments")
    public ResponseEntity<IncidentIrsAssignment> createAssignment(
            @PathVariable UUID incidentId,
            @RequestBody Map<String, Object> payload,
            @RequestHeader(value = "X-Operator-Name", defaultValue = "Administrator") String operatorName) {

        UUID roleId = UUID.fromString((String) payload.get("roleDefinitionId"));
        UUID personnelId = UUID.fromString((String) payload.get("personnelId"));
        String typeStr = (String) payload.getOrDefault("assignmentType", "OFFICIAL_DESIGNATION");
        AssignmentType type = AssignmentType.valueOf(typeStr);
        String appointedBy = (String) payload.getOrDefault("appointedBy", operatorName);
        String notes = (String) payload.get("notes");

        IncidentIrsAssignment created = irsService.assignPersonnelToRole(
                incidentId, roleId, personnelId, type, appointedBy, notes, operatorName
        );
        return ResponseEntity.status(HttpStatus.CREATED).body(created);
    }

    @DeleteMapping("/assignments/{assignmentId}")
    public ResponseEntity<Void> revokeAssignment(
            @PathVariable UUID assignmentId,
            @RequestParam(defaultValue = "Relieved of duty") String reason,
            @RequestHeader(value = "X-Operator-Name", defaultValue = "Administrator") String operatorName) {
        irsService.revokeAssignment(assignmentId, reason, operatorName);
        return ResponseEntity.noContent().build();
    }

    // Audit logs
    @GetMapping("/audit-logs")
    public ResponseEntity<List<OperationalAuditEvent>> getAuditLogs(
            @RequestParam(required = false) UUID incidentId) {
        return ResponseEntity.ok(irsService.getAuditTrail(incidentId));
    }
}
