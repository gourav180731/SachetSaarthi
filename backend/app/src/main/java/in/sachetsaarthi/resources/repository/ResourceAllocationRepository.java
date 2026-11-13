package in.sachetsaarthi.resources.repository;

import in.sachetsaarthi.resources.domain.AllocationStatus;
import in.sachetsaarthi.resources.domain.ResourceAllocation;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.UUID;

@Repository
public interface ResourceAllocationRepository extends JpaRepository<ResourceAllocation, UUID> {
    List<ResourceAllocation> findByResourceId(UUID resourceId);
    List<ResourceAllocation> findByCaseId(UUID caseId);
    List<ResourceAllocation> findByIncidentId(UUID incidentId);
    List<ResourceAllocation> findByIncidentIdAndStatus(UUID incidentId, AllocationStatus status);
}
