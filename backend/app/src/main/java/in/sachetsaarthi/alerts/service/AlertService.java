package in.sachetsaarthi.alerts.service;

import in.sachetsaarthi.alerts.domain.Alert;
import in.sachetsaarthi.alerts.domain.AlertArea;
import in.sachetsaarthi.alerts.domain.AlertHistory;
import in.sachetsaarthi.alerts.domain.AlertSourceType;
import in.sachetsaarthi.alerts.domain.AlertStatus;
import in.sachetsaarthi.alerts.domain.Certainty;
import in.sachetsaarthi.alerts.domain.MessageType;
import in.sachetsaarthi.alerts.domain.Severity;
import in.sachetsaarthi.alerts.domain.Urgency;
import in.sachetsaarthi.alerts.dto.AlertResponse;
import in.sachetsaarthi.alerts.dto.ManualAlertRequest;
import in.sachetsaarthi.alerts.dto.UpdateAlertRequest;
import in.sachetsaarthi.alerts.geo.AlertAreaGeometryWriter;
import in.sachetsaarthi.alerts.geo.GeoJsonUtil;
import in.sachetsaarthi.alerts.geo.GeoPoint;
import in.sachetsaarthi.alerts.geo.GeoService;
import in.sachetsaarthi.alerts.repository.AlertHistoryRepository;
import in.sachetsaarthi.alerts.repository.AlertRepository;
import in.sachetsaarthi.common.error.ResourceNotFoundException;
import in.sachetsaarthi.common.error.ValidationException;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

/**
 * Core alert service: creation, normalization, retrieval, update, cancellation, expiry
 * handling, and duplicate detection for source-agnostic {@link Alert} entities (Layer 2).
 * See docs/alerts/ALERT_LIFECYCLE.md and docs/alerts/ALERT_SOURCE_STRATEGY.md.
 */
@Service
public class AlertService {

    private static final String MANUAL_SOURCE_CODE = "manual-adapter";

    private final AlertRepository alertRepository;
    private final AlertHistoryRepository historyRepository;
    private final AlertLifecycleService lifecycleService;
    private final GeoService geoService;
    private final ObjectProvider<AlertAreaGeometryWriter> geometryWriterProvider;

    public AlertService(AlertRepository alertRepository,
                        AlertHistoryRepository historyRepository,
                        AlertLifecycleService lifecycleService,
                        GeoService geoService,
                        ObjectProvider<AlertAreaGeometryWriter> geometryWriterProvider) {
        this.alertRepository = alertRepository;
        this.historyRepository = historyRepository;
        this.lifecycleService = lifecycleService;
        this.geoService = geoService;
        this.geometryWriterProvider = geometryWriterProvider;
    }

    /** Returns active alerts whose geographic area contains the supplied point. */
    @Transactional(readOnly = true)
    public List<in.sachetsaarthi.alerts.geo.GeoMatchResult> nearby(double latitude, double longitude) {
        return geoService.findActiveAlertsContaining(new GeoPoint(latitude, longitude));
    }

    /** Whether real spatial (PostGIS) matching is enabled for the current profile. */
    public boolean isSpatialEnabled() {
        return geoService.isSpatialEnabled();
    }

    /**
     * Creates a normalized manual alert. Manual alerts are a temporary development input
     * (Rule 3) but flow through the same normalized model as all other sources.
     */
    @Transactional
    public AlertResponse createManualAlert(ManualAlertRequest request, String actor) {
        validateTimeConsistency(request.effectiveTime(), request.onsetTime(), request.expiryTime());

        if (alertRepository.existsByIdentifierAndSender(request.identifier(), request.sender())) {
            throw new ValidationException("Duplicate alert: identifier '" + request.identifier()
                    + "' from sender '" + request.sender() + "' already exists");
        }

        Alert alert = new Alert(
                UUID.randomUUID(),
                request.identifier(),
                request.sender(),
                Instant.now(),
                AlertStatus.DRAFT,
                MessageType.ALERT,
                request.event(),
                request.urgency(),
                request.severity(),
                request.certainty(),
                request.effectiveTime(),
                request.expiryTime(),
                request.headline(),
                request.description(),
                request.language(),
                AlertSourceType.MANUAL
        );
        alert.setScope(request.scope());
        alert.setCategory(request.category());
        alert.setOnsetTime(request.onsetTime());
        alert.setInstruction(request.instruction());
        alert.setSourceCode(MANUAL_SOURCE_CODE);
        alert.setOriginalPayload(toManualPayload(request));

        if (request.areas() != null) {
            for (ManualAlertRequest.AreaRequest areaReq : request.areas()) {
                AlertArea area = new AlertArea(UUID.randomUUID());
                area.setAreaDescription(areaReq.areaDescription());
                if (areaReq.polygon() != null && !areaReq.polygon().isEmpty()) {
                    area.setPolygonGeoJson(GeoJsonUtil.toPolygonGeoJson(areaReq.polygon()));
                }
                if (areaReq.circle() != null) {
                    area.setCircleGeoJson(GeoJsonUtil.toCircleGeoJson(
                            areaReq.circle().latitude(),
                            areaReq.circle().longitude(),
                            areaReq.circle().radiusKm()));
                }
                alert.addArea(area);
            }
        }

        Alert saved = alertRepository.saveAndFlush(alert);
        writeAreaGeometry(saved);
        lifecycleService.record(saved, null, AlertStatus.DRAFT, actor, "Manual alert created");
        return AlertResponse.from(saved);
    }

    /**
     * Writes PostGIS geometry columns for an alert's areas. Only active when a spatial profile
     * is in use ({@link AlertAreaGeometryWriter} is absent under the H2 test profile).
     *
     * <p>The alert must already be flushed so the area rows exist before the native geometry
     * UPDATE runs. Callers use {@code saveAndFlush} where necessary.</p>
     */
    void writeAreaGeometry(Alert alert) {
        AlertAreaGeometryWriter writer = geometryWriterProvider.getIfAvailable();
        if (writer == null) {
            return;
        }
        for (AlertArea area : alert.getAreas()) {
            if (area.getPolygonGeoJson() != null) {
                writer.setPolygonFromGeoJson(area.getId(), area.getPolygonGeoJson());
            }
            if (area.getCircleGeoJson() != null) {
                double[] circle = GeoJsonUtil.parseCircleGeoJson(area.getCircleGeoJson());
                if (circle != null) {
                    writer.setCircle(area.getId(), circle[0], circle[1], circle[2] * 1000.0);
                }
            }
        }
    }

    /**
     * Updates mutable fields of an alert (update is represented as a new ACTIVE state
     * transition on the same alert record; history is preserved). See docs/alerts/ALERT_LIFECYCLE.md.
     */
    @Transactional
    public AlertResponse updateAlert(UUID id, UpdateAlertRequest request, String actor) {
        Alert alert = alertRepository.findByIdWithAreas(id)
                .orElseThrow(() -> new ResourceNotFoundException("Alert not found: " + id));

        if (alert.getStatus() == AlertStatus.CANCELLED || alert.getStatus() == AlertStatus.EXPIRED) {
            throw new ValidationException("Cannot update an alert that is " + alert.getStatus());
        }
        validateTimeConsistency(request.effectiveTime(), request.onsetTime(), request.expiryTime());

        AlertStatus previous = alert.getStatus();
        alert.setHeadline(request.headline());
        alert.setDescription(request.description());
        alert.setInstruction(request.instruction());
        alert.setSeverity(request.severity());
        alert.setUrgency(request.urgency());
        alert.setCertainty(request.certainty());
        alert.setEffectiveTime(request.effectiveTime());
        alert.setOnsetTime(request.onsetTime());
        alert.setExpiryTime(request.expiryTime());
        alert.setMessageType(MessageType.UPDATE);
        alert.touch();

        Alert saved = alertRepository.save(alert);
        lifecycleService.record(saved, previous, previous, actor, "Alert updated");
        return AlertResponse.from(saved);
    }

    /**
     * Cancels an active alert. Cancellation is terminal; cancelled alerts are excluded from
     * active results and geographic matching.
     */
    @Transactional
    public AlertResponse cancelAlert(UUID id, String reason, String actor) {
        Alert alert = alertRepository.findByIdWithAreas(id)
                .orElseThrow(() -> new ResourceNotFoundException("Alert not found: " + id));

        AlertStatus previous = alert.getStatus();
        lifecycleService.assertTransitionAllowed(previous, AlertStatus.CANCELLED);
        alert.setStatus(AlertStatus.CANCELLED);
        alert.setMessageType(MessageType.CANCEL);
        alert.touch();

        Alert saved = alertRepository.save(alert);
        lifecycleService.record(saved, previous, AlertStatus.CANCELLED, actor, reason);
        return AlertResponse.from(saved);
    }

    /**
     * Persists a normalized alert produced by an adapter (e.g., CAP). Handles duplicate
     * detection by (sender, identifier).
     */
    @Transactional
    public NormalizationResult saveNormalized(Alert alert, String actor) {
        boolean duplicate = alertRepository.existsByIdentifierAndSender(
                alert.getIdentifier(), alert.getSender());
        Alert saved = alertRepository.saveAndFlush(alert);
        writeAreaGeometry(saved);
        lifecycleService.record(saved, null, saved.getStatus(), actor, "Alert ingested and normalized");
        return new NormalizationResult(saved, duplicate);
    }

    @Transactional(readOnly = true)
    public AlertResponse getById(UUID id) {
        Alert alert = alertRepository.findByIdWithAreas(id)
                .orElseThrow(() -> new ResourceNotFoundException("Alert not found: " + id));
        return AlertResponse.from(alert);
    }

    @Transactional(readOnly = true)
    public Page<AlertResponse> list(AlertStatus status, Pageable pageable) {
        Page<Alert> page = (status != null)
                ? alertRepository.findByStatusWithAreas(status, pageable)
                : alertRepository.findAllWithAreas(pageable);
        return page.map(AlertResponse::from);
    }

    @Transactional(readOnly = true)
    public List<AlertHistory> history(UUID alertId) {
        if (!alertRepository.existsById(alertId)) {
            throw new ResourceNotFoundException("Alert not found: " + alertId);
        }
        return historyRepository.findByAlertIdOrderByChangedAtAsc(alertId);
    }

    /**
     * Marks all active alerts whose expiry has passed as EXPIRED and returns how many changed.
     * Invoked by the scheduled expiry job and can be invoked in tests.
     */
    @Transactional
    public int expireOverdueAlerts() {
        Instant now = Instant.now();
        List<Alert> overdue = alertRepository.findByStatusAndExpiryTimeBefore(AlertStatus.ACTIVE, now);
        for (Alert alert : overdue) {
            if (alert.markExpiredIfNeeded(now)) {
                alertRepository.save(alert);
                lifecycleService.record(alert, AlertStatus.ACTIVE, AlertStatus.EXPIRED, "system",
                        "Expiry time reached");
            }
        }
        return overdue.size();
    }

    Optional<Alert> findEntity(UUID id) {
        return alertRepository.findById(id);
    }

    private void validateTimeConsistency(Instant effective, Instant onset, Instant expiry) {
        if (effective != null && expiry != null && expiry.isBefore(effective)) {
            throw new ValidationException("expiryTime must not be before effectiveTime");
        }
        if (onset != null && effective != null && onset.isBefore(effective)) {
            throw new ValidationException("onsetTime must not be before effectiveTime");
        }
        if (onset != null && expiry != null && onset.isAfter(expiry)) {
            throw new ValidationException("onsetTime must not be after expiryTime");
        }
    }

    private String toManualPayload(ManualAlertRequest request) {
        // Preserve the original manual input as the original payload for traceability.
        return "manual-alert:identifier=" + request.identifier()
                + ";sender=" + request.sender()
                + ";event=" + request.event()
                + ";language=" + request.language();
    }
}
