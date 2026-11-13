package in.sachetsaarthi.alerts.api;

import in.sachetsaarthi.alerts.domain.AlertHistory;
import in.sachetsaarthi.alerts.dto.AlertResponse;
import in.sachetsaarthi.alerts.dto.GeoMatchRequest;
import in.sachetsaarthi.alerts.dto.GeoMatchResponse;
import in.sachetsaarthi.alerts.dto.ManualAlertRequest;
import in.sachetsaarthi.alerts.dto.UpdateAlertRequest;
import in.sachetsaarthi.alerts.geo.GeoMatchResult;
import in.sachetsaarthi.alerts.service.AlertService;
import in.sachetsaarthi.alerts.service.CapIngestionService;
import in.sachetsaarthi.alerts.service.NormalizationResult;
import in.sachetsaarthi.alerts.domain.AlertStatus;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RequestPart;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.List;
import java.util.UUID;

/**
 * Alert REST API (Layer 2). Versioned under {@code /api/v1/alerts}.
 * See docs/backend/API_DESIGN.md.
 */
@RestController
@RequestMapping("/api/v1/alerts")
@Tag(name = "Alerts", description = "Alert ingestion, retrieval, and lifecycle")
public class AlertController {

    private final AlertService alertService;
    private final CapIngestionService capIngestionService;

    public AlertController(AlertService alertService, CapIngestionService capIngestionService) {
        this.alertService = alertService;
        this.capIngestionService = capIngestionService;
    }

    @PostMapping("/manual")
    @Operation(summary = "Create a manual (development) alert")
    public ResponseEntity<AlertResponse> createManual(@Valid @RequestBody ManualAlertRequest request) {
        AlertResponse response = alertService.createManualAlert(request, "admin");
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @PostMapping(value = "/cap", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    @Operation(summary = "Ingest a CAP 1.2 XML alert from an uploaded file")
    public ResponseEntity<AlertResponse> ingestCapFile(@RequestPart("file") MultipartFile file) throws IOException {
        NormalizationResult result = capIngestionService.ingest(file.getBytes(), "admin");
        return ResponseEntity.status(HttpStatus.CREATED).body(AlertResponse.from(result.alert()));
    }

    @PostMapping(value = "/cap", consumes = MediaType.APPLICATION_XML_VALUE)
    @Operation(summary = "Ingest a CAP 1.2 XML alert from a raw XML body")
    public ResponseEntity<AlertResponse> ingestCapXml(@RequestBody byte[] xml) {
        NormalizationResult result = capIngestionService.ingest(xml, "admin");
        return ResponseEntity.status(HttpStatus.CREATED).body(AlertResponse.from(result.alert()));
    }

    @GetMapping
    @Operation(summary = "List alerts, optionally filtered by status")
    public ResponseEntity<Page<AlertResponse>> list(
            @RequestParam(required = false) AlertStatus status,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {
        Page<AlertResponse> result = alertService.list(status, PageRequest.of(page, size));
        return ResponseEntity.ok(result);
    }

    @GetMapping("/active")
    @Operation(summary = "Get list of currently active alerts for citizen assistance")
    public ResponseEntity<List<AlertResponse>> getActiveAlerts() {
        Page<AlertResponse> result = alertService.list(AlertStatus.ACTIVE, PageRequest.of(0, 50));
        return ResponseEntity.ok(result.getContent());
    }

    @GetMapping("/{alertId}")
    @Operation(summary = "Get an alert by id")
    public ResponseEntity<AlertResponse> get(@PathVariable UUID alertId) {
        return ResponseEntity.ok(alertService.getById(alertId));
    }

    @GetMapping("/{alertId}/history")
    @Operation(summary = "Get the lifecycle history of an alert")
    public ResponseEntity<List<HistoryEntry>> history(@PathVariable UUID alertId) {
        List<HistoryEntry> entries = alertService.history(alertId).stream()
                .map(HistoryEntry::from)
                .toList();
        return ResponseEntity.ok(entries);
    }

    @PutMapping("/{alertId}")
    @Operation(summary = "Update an existing alert")
    public ResponseEntity<AlertResponse> update(@PathVariable UUID alertId,
                                                @Valid @RequestBody UpdateAlertRequest request) {
        return ResponseEntity.ok(alertService.updateAlert(alertId, request, "admin"));
    }

    @PostMapping("/{alertId}/cancel")
    @Operation(summary = "Cancel an alert")
    public ResponseEntity<AlertResponse> cancel(@PathVariable UUID alertId,
                                                @RequestParam(required = false) String reason) {
        return ResponseEntity.ok(alertService.cancelAlert(alertId,
                reason != null ? reason : "Cancelled by administrator", "admin"));
    }

    @GetMapping("/nearby")
    @Operation(summary = "Find active alerts whose geographic area contains the supplied point")
    public ResponseEntity<GeoMatchResponse> nearby(@RequestParam double latitude,
                                                   @RequestParam double longitude) {
        List<GeoMatchResult> results = alertService.nearby(latitude, longitude);
        return ResponseEntity.ok(GeoMatchResponse.of(latitude, longitude,
                alertService.isSpatialEnabled(), results));
    }

    @PostMapping("/geo/match")
    @Operation(summary = "Find active alerts matching a supplied location (POST variant)")
    public ResponseEntity<GeoMatchResponse> geoMatch(@Valid @RequestBody GeoMatchRequest request) {
        List<GeoMatchResult> results = alertService.nearby(request.latitude(), request.longitude());
        return ResponseEntity.ok(GeoMatchResponse.of(request.latitude(), request.longitude(),
                alertService.isSpatialEnabled(), results));
    }

    /** History read model. */
    public record HistoryEntry(UUID id, String previousState, String newState, String actor,
                               String reason, String changedAt) {
        static HistoryEntry from(AlertHistory h) {
            return new HistoryEntry(
                    h.getId(),
                    h.getPreviousState() != null ? h.getPreviousState().name() : null,
                    h.getNewState().name(),
                    h.getActor(),
                    h.getReason(),
                    h.getChangedAt().toString());
        }
    }
}
