package in.sachetsaarthi.irs.repository;

import in.sachetsaarthi.irs.domain.IncidentIrsAssignment;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.UUID;

@Repository
public interface IncidentIrsAssignmentRepository extends JpaRepository<IncidentIrsAssignment, UUID> {
    List<IncidentIrsAssignment> findByIncidentId(UUID incidentId);
    List<IncidentIrsAssignment> findByIncidentIdAndActive(UUID incidentId, boolean active);
    List<IncidentIrsAssignment> findByPersonnelId(UUID personnelId);
}
