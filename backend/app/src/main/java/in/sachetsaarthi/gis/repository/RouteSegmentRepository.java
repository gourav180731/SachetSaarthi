package in.sachetsaarthi.gis.repository;

import in.sachetsaarthi.gis.domain.RouteSegment;
import in.sachetsaarthi.gis.domain.RouteStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.UUID;

@Repository
public interface RouteSegmentRepository extends JpaRepository<RouteSegment, UUID> {
    List<RouteSegment> findByIncidentId(UUID incidentId);
    List<RouteSegment> findByStatus(RouteStatus status);
    List<RouteSegment> findByIncidentIdAndStatus(UUID incidentId, RouteStatus status);
}
