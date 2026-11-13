package in.sachetsaarthi.resources.service;

import in.sachetsaarthi.irs.domain.OperationalAuditEvent;
import in.sachetsaarthi.irs.repository.OperationalAuditEventRepository;
import in.sachetsaarthi.resources.domain.*;
import in.sachetsaarthi.resources.repository.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Service
public class EmergencyResourceService {

    private final ResourceCategoryRepository categoryRepository;
    private final EmergencyResourceRepository resourceRepository;
    private final ResourceAllocationRepository allocationRepository;
    private final ResourceRequirementEstimateRepository estimateRepository;
    private final OperationalAuditEventRepository auditRepository;

    public EmergencyResourceService(ResourceCategoryRepository categoryRepository,
                                    EmergencyResourceRepository resourceRepository,
                                    ResourceAllocationRepository allocationRepository,
                                    ResourceRequirementEstimateRepository estimateRepository,
                                    OperationalAuditEventRepository auditRepository) {
        this.categoryRepository = categoryRepository;
        this.resourceRepository = resourceRepository;
        this.allocationRepository = allocationRepository;
        this.estimateRepository = estimateRepository;
        this.auditRepository = auditRepository;
    }

    // Categories
    @Transactional(readOnly = true)
    public List<ResourceCategory> listCategories() {
        return categoryRepository.findAllByOrderByDisplayOrderAsc();
    }

    // Inventory
    @Transactional
    public EmergencyResource createResource(EmergencyResource resource, String actor) {
        if (resource.getId() == null) {
            resource.setId(UUID.randomUUID());
        }
        resource.setCreatedAt(Instant.now());
        resource.setUpdatedAt(Instant.now());
        resource.setLastVerifiedAt(Instant.now());
        if (resource.getVerifiedBy() == null) {
            resource.setVerifiedBy(actor);
        }

        EmergencyResource saved = resourceRepository.save(resource);
        recordAudit(saved.getIncidentId(), "RESOURCE_REGISTERED", actor,
                "Registered resource: " + saved.getResourceName() + " (" + saved.getTotalQuantity() + " " + saved.getUnitOfMeasure() + ")");
        return saved;
    }

    @Transactional(readOnly = true)
    public List<EmergencyResource> listResources(UUID incidentId) {
        if (incidentId != null) {
            return resourceRepository.findByIncidentId(incidentId);
        }
        return resourceRepository.findAll();
    }

    @Transactional(readOnly = true)
    public Optional<EmergencyResource> getResource(UUID id) {
        return resourceRepository.findById(id);
    }

    // Transactional Allocation & Movement Operations
    @Transactional
    public ResourceAllocation reserveResource(UUID resourceId, UUID caseId, UUID incidentId,
                                              int quantity, String requestedBy, String notes) {
        if (quantity <= 0) {
            throw new IllegalArgumentException("Allocation quantity must be greater than zero. Requested: " + quantity);
        }

        EmergencyResource resource = resourceRepository.findById(resourceId)
                .orElseThrow(() -> new IllegalArgumentException("Resource not found: " + resourceId));

        if (resource.getAvailableQuantity() < quantity) {
            throw new IllegalStateException("Insufficient available stock for resource " + resource.getResourceName() +
                    ". Available: " + resource.getAvailableQuantity() + ", Requested: " + quantity);
        }

        // Lock & reserve
        resource.setAvailableQuantity(resource.getAvailableQuantity() - quantity);
        resource.setReservedQuantity(resource.getReservedQuantity() + quantity);
        resource.setUpdatedAt(Instant.now());
        resourceRepository.save(resource);

        ResourceAllocation allocation = new ResourceAllocation(
                UUID.randomUUID(), resourceId, caseId, incidentId, quantity,
                AllocationStatus.RESERVED, requestedBy, null, notes
        );
        ResourceAllocation savedAllocation = allocationRepository.save(allocation);

        recordAudit(incidentId, "RESOURCE_RESERVED", requestedBy,
                "Reserved " + quantity + " " + resource.getUnitOfMeasure() + " of " + resource.getResourceName() +
                (caseId != null ? " for Case ID: " + caseId : ""));
        return savedAllocation;
    }

    @Transactional
    public ResourceAllocation recordDispatch(UUID allocationId, String approvedBy, String notes) {
        ResourceAllocation allocation = allocationRepository.findById(allocationId)
                .orElseThrow(() -> new IllegalArgumentException("Allocation not found: " + allocationId));

        if (allocation.getStatus() != AllocationStatus.RESERVED) {
            throw new IllegalStateException("Only RESERVED allocations can be marked DISPATCHED. Current: " + allocation.getStatus());
        }

        EmergencyResource resource = resourceRepository.findById(allocation.getResourceId())
                .orElseThrow(() -> new IllegalArgumentException("Resource not found: " + allocation.getResourceId()));

        resource.setReservedQuantity(Math.max(0, resource.getReservedQuantity() - allocation.getAllocatedQuantity()));
        resource.setDispatchedQuantity(resource.getDispatchedQuantity() + allocation.getAllocatedQuantity());
        resource.setUpdatedAt(Instant.now());
        resourceRepository.save(resource);

        allocation.setStatus(AllocationStatus.DISPATCHED);
        allocation.setApprovedBy(approvedBy);
        allocation.setDispatchedAt(Instant.now());
        if (notes != null) {
            allocation.setNotes(notes);
        }
        allocation.setUpdatedAt(Instant.now());
        ResourceAllocation saved = allocationRepository.save(allocation);

        recordAudit(allocation.getIncidentId(), "RESOURCE_DISPATCHED", approvedBy,
                "Dispatched allocation ID: " + allocationId + " (" + allocation.getAllocatedQuantity() + " " + resource.getResourceName() + ")");
        return saved;
    }

    @Transactional
    public ResourceAllocation recordReturn(UUID allocationId, int returnedQty, String actor, String notes) {
        ResourceAllocation allocation = allocationRepository.findById(allocationId)
                .orElseThrow(() -> new IllegalArgumentException("Allocation not found: " + allocationId));

        EmergencyResource resource = resourceRepository.findById(allocation.getResourceId())
                .orElseThrow(() -> new IllegalArgumentException("Resource not found: " + allocation.getResourceId()));

        int qtyToReturn = returnedQty > 0 ? returnedQty : allocation.getAllocatedQuantity();

        resource.setDispatchedQuantity(Math.max(0, resource.getDispatchedQuantity() - qtyToReturn));
        resource.setAvailableQuantity(resource.getAvailableQuantity() + qtyToReturn);
        resource.setUpdatedAt(Instant.now());
        resourceRepository.save(resource);

        allocation.setStatus(AllocationStatus.RETURNED);
        allocation.setReturnedAt(Instant.now());
        if (notes != null) {
            allocation.setNotes(notes);
        }
        allocation.setUpdatedAt(Instant.now());
        ResourceAllocation saved = allocationRepository.save(allocation);

        recordAudit(allocation.getIncidentId(), "RESOURCE_RETURNED", actor,
                "Returned " + qtyToReturn + " units of " + resource.getResourceName() + " to inventory.");
        return saved;
    }

    @Transactional
    public ResourceAllocation recordConsumption(UUID allocationId, int consumedQty, String actor, String notes) {
        ResourceAllocation allocation = allocationRepository.findById(allocationId)
                .orElseThrow(() -> new IllegalArgumentException("Allocation not found: " + allocationId));

        EmergencyResource resource = resourceRepository.findById(allocation.getResourceId())
                .orElseThrow(() -> new IllegalArgumentException("Resource not found: " + allocation.getResourceId()));

        int qtyToConsume = consumedQty > 0 ? consumedQty : allocation.getAllocatedQuantity();

        resource.setDispatchedQuantity(Math.max(0, resource.getDispatchedQuantity() - qtyToConsume));
        resource.setTotalQuantity(Math.max(0, resource.getTotalQuantity() - qtyToConsume));
        if (resource.getTotalQuantity() == 0 && resource.getAvailableQuantity() == 0) {
            resource.setAvailabilityStatus(ResourceAvailabilityStatus.DEPLETED);
        }
        resource.setUpdatedAt(Instant.now());
        resourceRepository.save(resource);

        allocation.setStatus(AllocationStatus.CONSUMED);
        if (notes != null) {
            allocation.setNotes(notes);
        }
        allocation.setUpdatedAt(Instant.now());
        ResourceAllocation saved = allocationRepository.save(allocation);

        recordAudit(allocation.getIncidentId(), "RESOURCE_CONSUMED", actor,
                "Recorded consumption of " + qtyToConsume + " consumable units of " + resource.getResourceName());
        return saved;
    }

    // Gap Analysis
    @Transactional
    public ResourceRequirementEstimate estimateRequirementAndGap(UUID incidentId, UUID categoryId,
                                                                 int estimatedRequirement, String method,
                                                                 String assumptions, String approvedBy) {
        List<EmergencyResource> categoryResources = resourceRepository.findByIncidentIdAndCategoryId(incidentId, categoryId);
        int totalAvailable = categoryResources.stream().mapToInt(EmergencyResource::getAvailableQuantity).sum();
        int gap = Math.max(0, estimatedRequirement - totalAvailable);

        ResourceRequirementEstimate estimate = new ResourceRequirementEstimate(
                UUID.randomUUID(), incidentId, categoryId, estimatedRequirement,
                totalAvailable, gap, method, assumptions, approvedBy, Instant.now()
        );
        ResourceRequirementEstimate saved = estimateRepository.save(estimate);

        recordAudit(incidentId, "RESOURCE_GAP_CALCULATED", approvedBy,
                "Resource gap calculated: Requirement=" + estimatedRequirement + ", Available=" + totalAvailable + ", Gap=" + gap);
        return saved;
    }

    @Transactional(readOnly = true)
    public List<ResourceRequirementEstimate> getEstimates(UUID incidentId) {
        return estimateRepository.findByIncidentId(incidentId);
    }

    @Transactional(readOnly = true)
    public List<ResourceAllocation> listAllocations(UUID incidentId) {
        if (incidentId != null) {
            return allocationRepository.findByIncidentId(incidentId);
        }
        return allocationRepository.findAll();
    }

    private void recordAudit(UUID incidentId, String action, String actor, String details) {
        OperationalAuditEvent event = new OperationalAuditEvent(
                UUID.randomUUID(), incidentId, "RESOURCES", action,
                actor != null ? actor : "SYSTEM", "LOGISTICS",
                "Resource", null, details, "127.0.0.1"
        );
        auditRepository.save(event);
    }
}
