package in.sachetsaarthi.gis.service;

import in.sachetsaarthi.gis.domain.*;
import in.sachetsaarthi.gis.repository.HazardZoneRepository;
import in.sachetsaarthi.gis.repository.RouteSegmentRepository;
import in.sachetsaarthi.shelters.domain.EmergencyShelter;
import in.sachetsaarthi.shelters.service.ShelterService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.*;
import java.util.stream.Collectors;

@Service
public class EvacuationRouteService {

    private final RouteSegmentRepository routeSegmentRepository;
    private final HazardZoneRepository hazardZoneRepository;
    private final ShelterService shelterService;

    public EvacuationRouteService(RouteSegmentRepository routeSegmentRepository,
                                  HazardZoneRepository hazardZoneRepository,
                                  ShelterService shelterService) {
        this.routeSegmentRepository = routeSegmentRepository;
        this.hazardZoneRepository = hazardZoneRepository;
        this.shelterService = shelterService;
    }

    // Route Segments
    @Transactional
    public RouteSegment createRouteSegment(RouteSegment segment, String actor) {
        if (segment.getId() == null) {
            segment.setId(UUID.randomUUID());
        }
        segment.setCreatedAt(Instant.now());
        segment.setUpdatedAt(Instant.now());
        segment.setLastVerifiedAt(Instant.now());
        if (segment.getVerifiedBy() == null) {
            segment.setVerifiedBy(actor);
        }
        return routeSegmentRepository.save(segment);
    }

    @Transactional(readOnly = true)
    public List<RouteSegment> listAllRouteSegments() {
        return routeSegmentRepository.findAll();
    }

    @Transactional(readOnly = true)
    public List<RouteSegment> listByIncident(UUID incidentId) {
        return routeSegmentRepository.findByIncidentId(incidentId);
    }

    // Hazard Zones
    @Transactional
    public HazardZone createHazardZone(HazardZone zone, String actor) {
        if (zone.getId() == null) {
            zone.setId(UUID.randomUUID());
        }
        zone.setCreatedAt(Instant.now());
        zone.setReportedAt(Instant.now());
        if (zone.getVerifiedBy() == null) {
            zone.setVerifiedBy(actor);
        }
        return hazardZoneRepository.save(zone);
    }

    @Transactional(readOnly = true)
    public List<HazardZone> listActiveHazardZones(UUID incidentId) {
        if (incidentId != null) {
            return hazardZoneRepository.findByIncidentIdAndActive(incidentId, true);
        }
        return hazardZoneRepository.findByActive(true);
    }

    // Safety checks
    @Transactional(readOnly = true)
    public Optional<HazardZone> findActiveHazardAtPoint(double lat, double lon) {
        return hazardZoneRepository.findByActive(true).stream()
                .filter(zone -> zone.containsPoint(lat, lon))
                .findFirst();
    }

    @Transactional(readOnly = true)
    public EvacuationGuidanceResult evaluateEvacuationSafety(double citizenLat, double citizenLon, UUID incidentId) {
        Optional<HazardZone> currentHazard = findActiveHazardAtPoint(citizenLat, citizenLon);
        List<EmergencyShelter> nearbyShelters = shelterService.findNearbyShelters(citizenLat, citizenLon, 20.0);
        List<RouteSegment> segments = incidentId != null
                ? routeSegmentRepository.findByIncidentId(incidentId)
                : routeSegmentRepository.findAll();

        boolean inImmediateHazard = currentHazard.isPresent();
        String hazardDescription = currentHazard.map(h ->
                "DANGER: You are inside active hazard zone '" + h.getZoneName() + "' (Severity: " + h.getSeverity() +
                (h.getWaterDepthCm() != null ? ", water depth approx " + h.getWaterDepthCm() + "cm" : "") +
                (h.isEvacuationOrdered() ? ". EVACUATION ORDERED BY ADMINISTRATION." : "")
        ).orElse("No immediate confirmed hazard polygon intersecting reported GPS coordinates.");

        // Check if any nearby routes are blocked
        List<RouteSegment> blockedNearby = segments.stream()
                .filter(s -> s.getStatus() == RouteStatus.BLOCKED || s.getStatus() == RouteStatus.FLOODED)
                .collect(Collectors.toList());

        List<String> warnings = new ArrayList<>();
        if (inImmediateHazard) {
            warnings.add("Active hazard in immediate area. Do not attempt to cross unknown floodwaters.");
        }
        for (RouteSegment blocked : blockedNearby) {
            warnings.add("ROAD BLOCKED/FLOODED: " + blocked.getRouteName() + " (" + blocked.getStartPointName() + " to " +
                    blocked.getEndPointName() + ") water depth: " + blocked.getWaterDepthCm() + "cm. " + blocked.getNotes());
        }

        // Available safe corridors
        List<RouteSegment> safeCorridors = segments.stream()
                .filter(s -> s.getStatus() == RouteStatus.OPEN && s.isSafeForFourWheelers())
                .collect(Collectors.toList());

        EmergencyShelter targetShelter = nearbyShelters.isEmpty() ? null : nearbyShelters.get(0);

        return new EvacuationGuidanceResult(
                inImmediateHazard,
                hazardDescription,
                targetShelter,
                nearbyShelters,
                safeCorridors,
                blockedNearby,
                warnings,
                "Routing limitation: Straight-line paths are never safe evacuation routes during flood events. Follow verified highway corridors and local district administration instructions."
        );
    }

    public record EvacuationGuidanceResult(
            boolean insideHazardZone,
            String hazardDetails,
            EmergencyShelter recommendedShelter,
            List<EmergencyShelter> availableNearbyShelters,
            List<RouteSegment> openCorridors,
            List<RouteSegment> blockedCorridors,
            List<String> safetyWarnings,
            String routingLimitations
    ) {}
}
