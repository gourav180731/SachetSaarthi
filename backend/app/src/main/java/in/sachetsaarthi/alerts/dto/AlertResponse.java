package in.sachetsaarthi.alerts.dto;

import in.sachetsaarthi.alerts.domain.Alert;
import in.sachetsaarthi.alerts.domain.AlertArea;
import in.sachetsaarthi.alerts.domain.AlertSourceType;
import in.sachetsaarthi.alerts.domain.AlertStatus;
import in.sachetsaarthi.alerts.domain.Certainty;
import in.sachetsaarthi.alerts.domain.MessageType;
import in.sachetsaarthi.alerts.domain.Severity;
import in.sachetsaarthi.alerts.domain.Urgency;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

/**
 * Read model for an alert. Returned by the alert API instead of the JPA entity.
 */
public record AlertResponse(
        UUID id,
        String identifier,
        String sender,
        Instant sentAt,
        AlertStatus status,
        MessageType messageType,
        String scope,
        String event,
        String category,
        Urgency urgency,
        Severity severity,
        Certainty certainty,
        Instant effectiveTime,
        Instant onsetTime,
        Instant expiryTime,
        String headline,
        String description,
        String instruction,
        String language,
        String sourceCode,
        AlertSourceType sourceType,
        String validationStatus,
        boolean expired,
        List<AreaResponse> areas,
        Instant createdAt,
        Instant updatedAt
) {
    /** Area read model. */
    public record AreaResponse(String areaDescription, String polygonGeoJson, String circleGeoJson) {
    }

    public static AlertResponse from(Alert alert) {
        boolean expired = alert.getStatus() == AlertStatus.EXPIRED
                || (alert.getExpiryTime() != null && Instant.now().isAfter(alert.getExpiryTime()));
        List<AreaResponse> areas = alert.getAreas().stream()
                .map(AlertResponse::fromArea)
                .toList();
        return new AlertResponse(
                alert.getId(),
                alert.getIdentifier(),
                alert.getSender(),
                alert.getSentAt(),
                alert.getStatus(),
                alert.getMessageType(),
                alert.getScope(),
                alert.getEvent(),
                alert.getCategory(),
                alert.getUrgency(),
                alert.getSeverity(),
                alert.getCertainty(),
                alert.getEffectiveTime(),
                alert.getOnsetTime(),
                alert.getExpiryTime(),
                alert.getHeadline(),
                alert.getDescription(),
                alert.getInstruction(),
                alert.getLanguage(),
                alert.getSourceCode(),
                alert.getSourceType(),
                alert.getValidationStatus(),
                expired,
                areas,
                alert.getCreatedAt(),
                alert.getUpdatedAt()
        );
    }

    private static AreaResponse fromArea(AlertArea area) {
        return new AreaResponse(area.getAreaDescription(), area.getPolygonGeoJson(), area.getCircleGeoJson());
    }
}
