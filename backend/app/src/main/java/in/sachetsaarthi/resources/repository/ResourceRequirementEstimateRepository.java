package in.sachetsaarthi.resources.repository;

import in.sachetsaarthi.resources.domain.ResourceRequirementEstimate;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.UUID;

@Repository
public interface ResourceRequirementEstimateRepository extends JpaRepository<ResourceRequirementEstimate, UUID> {
    List<ResourceRequirementEstimate> findByIncidentId(UUID incidentId);
}
