package in.sachetsaarthi.resources.api;

import in.sachetsaarthi.resources.domain.*;
import in.sachetsaarthi.resources.service.EmergencyResourceService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/resources")
@CrossOrigin(origins = "*")
public class ResourceController {

    private final EmergencyResourceService resourceService;

    public ResourceController(EmergencyResourceService resourceService) {
        this.resourceService = resourceService;
    }

    @GetMapping("/categories")
    public ResponseEntity<List<ResourceCategory>> listCategories() {
        return ResponseEntity.ok(resourceService.listCategories());
    }

    @GetMapping
    public ResponseEntity<List<EmergencyResource>> listResources(@RequestParam(required = false) UUID incidentId) {
        return ResponseEntity.ok(resourceService.listResources(incidentId));
    }

    @GetMapping("/{id}")
    public ResponseEntity<EmergencyResource> getResource(@PathVariable UUID id) {
        return resourceService.getResource(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @PostMapping
    public ResponseEntity<EmergencyResource> createResource(
            @Valid @RequestBody EmergencyResource resource,
            @RequestHeader(value = "X-Operator-Name", defaultValue = "Logistics Officer") String operatorName) {
        EmergencyResource created = resourceService.createResource(resource, operatorName);
        return ResponseEntity.status(HttpStatus.CREATED).body(created);
    }

    @GetMapping("/allocations")
    public ResponseEntity<List<ResourceAllocation>> listAllocations(@RequestParam(required = false) UUID incidentId) {
        return ResponseEntity.ok(resourceService.listAllocations(incidentId));
    }

    @PostMapping("/allocations/reserve")
    public ResponseEntity<ResourceAllocation> reserveResource(
            @RequestBody Map<String, Object> payload,
            @RequestHeader(value = "X-Operator-Name", defaultValue = "Logistics Officer") String operatorName) {

        UUID resourceId = UUID.fromString((String) payload.get("resourceId"));
        UUID caseId = payload.get("caseId") != null ? UUID.fromString((String) payload.get("caseId")) : null;
        UUID incidentId = UUID.fromString((String) payload.get("incidentId"));
        int quantity = ((Number) payload.get("quantity")).intValue();
        String notes = (String) payload.get("notes");
        String requestedBy = (String) payload.getOrDefault("requestedBy", operatorName);

        ResourceAllocation allocation = resourceService.reserveResource(resourceId, caseId, incidentId, quantity, requestedBy, notes);
        return ResponseEntity.status(HttpStatus.CREATED).body(allocation);
    }

    @PostMapping("/allocations/{id}/dispatch")
    public ResponseEntity<ResourceAllocation> dispatchAllocation(
            @PathVariable UUID id,
            @RequestBody(required = false) Map<String, String> payload,
            @RequestHeader(value = "X-Operator-Name", defaultValue = "Operations Chief") String operatorName) {

        String notes = payload != null ? payload.get("notes") : null;
        String approvedBy = payload != null ? payload.getOrDefault("approvedBy", operatorName) : operatorName;

        ResourceAllocation dispatched = resourceService.recordDispatch(id, approvedBy, notes);
        return ResponseEntity.ok(dispatched);
    }

    @PostMapping("/allocations/{id}/return")
    public ResponseEntity<ResourceAllocation> returnAllocation(
            @PathVariable UUID id,
            @RequestBody(required = false) Map<String, Object> payload,
            @RequestHeader(value = "X-Operator-Name", defaultValue = "Logistics Officer") String operatorName) {

        int returnedQty = payload != null && payload.containsKey("returnedQuantity")
                ? ((Number) payload.get("returnedQuantity")).intValue() : 0;
        String notes = payload != null ? (String) payload.get("notes") : null;

        ResourceAllocation returned = resourceService.recordReturn(id, returnedQty, operatorName, notes);
        return ResponseEntity.ok(returned);
    }

    @PostMapping("/allocations/{id}/consume")
    public ResponseEntity<ResourceAllocation> consumeAllocation(
            @PathVariable UUID id,
            @RequestBody(required = false) Map<String, Object> payload,
            @RequestHeader(value = "X-Operator-Name", defaultValue = "Logistics Officer") String operatorName) {

        int consumedQty = payload != null && payload.containsKey("consumedQuantity")
                ? ((Number) payload.get("consumedQuantity")).intValue() : 0;
        String notes = payload != null ? (String) payload.get("notes") : null;

        ResourceAllocation consumed = resourceService.recordConsumption(id, consumedQty, operatorName, notes);
        return ResponseEntity.ok(consumed);
    }

    @GetMapping("/estimates")
    public ResponseEntity<List<ResourceRequirementEstimate>> getEstimates(@RequestParam UUID incidentId) {
        return ResponseEntity.ok(resourceService.getEstimates(incidentId));
    }

    @PostMapping("/estimates")
    public ResponseEntity<ResourceRequirementEstimate> createEstimate(
            @RequestBody Map<String, Object> payload,
            @RequestHeader(value = "X-Operator-Name", defaultValue = "Planning Section Chief") String operatorName) {

        UUID incidentId = UUID.fromString((String) payload.get("incidentId"));
        UUID categoryId = UUID.fromString((String) payload.get("categoryId"));
        int requirement = ((Number) payload.get("estimatedRequirement")).intValue();
        String method = (String) payload.getOrDefault("calculationMethod", "FIELD_REPORT_SUMMATION");
        String assumptions = (String) payload.get("assumptions");
        String approvedBy = (String) payload.getOrDefault("approvedBy", operatorName);

        ResourceRequirementEstimate created = resourceService.estimateRequirementAndGap(
                incidentId, categoryId, requirement, method, assumptions, approvedBy
        );
        return ResponseEntity.status(HttpStatus.CREATED).body(created);
    }
}
