package in.sachetsaarthi.gis.repository;

import in.sachetsaarthi.gis.domain.HazardZone;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.UUID;

@Repository
public interface HazardZoneRepository extends JpaRepository<HazardZone, UUID> {
    List<HazardZone> findByIncidentId(UUID incidentId);
    List<HazardZone> findByIncidentIdAndActive(UUID incidentId, boolean active);
    List<HazardZone> findByActive(boolean active);
}
