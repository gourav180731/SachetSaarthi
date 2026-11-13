package in.sachetsaarthi.irs.repository;

import in.sachetsaarthi.irs.domain.DisasterType;
import in.sachetsaarthi.irs.domain.Incident;
import in.sachetsaarthi.irs.domain.IncidentStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface IncidentRepository extends JpaRepository<Incident, UUID> {
    Optional<Incident> findByIncidentNumber(String incidentNumber);
    List<Incident> findByStatus(IncidentStatus status);
    List<Incident> findByDisasterType(DisasterType disasterType);
    List<Incident> findByAdministrativeUnitId(UUID administrativeUnitId);
    List<Incident> findByIsDemonstration(boolean isDemonstration);
}
