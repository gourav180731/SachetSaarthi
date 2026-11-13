package in.sachetsaarthi.resources.repository;

import in.sachetsaarthi.resources.domain.EmergencyResource;
import in.sachetsaarthi.resources.domain.ResourceAvailabilityStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.UUID;

@Repository
public interface EmergencyResourceRepository extends JpaRepository<EmergencyResource, UUID> {
    List<EmergencyResource> findByIncidentId(UUID incidentId);
    List<EmergencyResource> findByCategoryId(UUID categoryId);
    List<EmergencyResource> findByIncidentIdAndCategoryId(UUID incidentId, UUID categoryId);
    List<EmergencyResource> findByAvailabilityStatus(ResourceAvailabilityStatus status);
}
