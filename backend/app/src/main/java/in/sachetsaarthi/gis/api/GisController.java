package in.sachetsaarthi.gis.api;

import in.sachetsaarthi.gis.domain.HazardZone;
import in.sachetsaarthi.gis.domain.RouteSegment;
import in.sachetsaarthi.gis.service.EvacuationRouteService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/gis")
@CrossOrigin(origins = "*")
public class GisController {

    private final EvacuationRouteService routeService;

    public GisController(EvacuationRouteService routeService) {
        this.routeService = routeService;
    }

    @GetMapping("/routes")
    public ResponseEntity<List<RouteSegment>> listRoutes(@RequestParam(required = false) UUID incidentId) {
        if (incidentId != null) {
            return ResponseEntity.ok(routeService.listByIncident(incidentId));
        }
        return ResponseEntity.ok(routeService.listAllRouteSegments());
    }

    @PostMapping("/routes")
    public ResponseEntity<RouteSegment> createRoute(
            @Valid @RequestBody RouteSegment segment,
            @RequestHeader(value = "X-Operator-Name", defaultValue = "GIS Officer") String operatorName) {
        RouteSegment created = routeService.createRouteSegment(segment, operatorName);
        return ResponseEntity.status(HttpStatus.CREATED).body(created);
    }

    @GetMapping("/hazards")
    public ResponseEntity<List<HazardZone>> listHazards(@RequestParam(required = false) UUID incidentId) {
        return ResponseEntity.ok(routeService.listActiveHazardZones(incidentId));
    }

    @PostMapping("/hazards")
    public ResponseEntity<HazardZone> createHazard(
            @Valid @RequestBody HazardZone zone,
            @RequestHeader(value = "X-Operator-Name", defaultValue = "GIS Officer") String operatorName) {
        HazardZone created = routeService.createHazardZone(zone, operatorName);
        return ResponseEntity.status(HttpStatus.CREATED).body(created);
    }

    @GetMapping("/evaluate-safety")
    public ResponseEntity<EvacuationRouteService.EvacuationGuidanceResult> evaluateSafety(
            @RequestParam double lat,
            @RequestParam double lon,
            @RequestParam(required = false) UUID incidentId) {
        return ResponseEntity.ok(routeService.evaluateEvacuationSafety(lat, lon, incidentId));
    }
}
