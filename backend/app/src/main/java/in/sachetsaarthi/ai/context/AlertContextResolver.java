package in.sachetsaarthi.ai.context;

import in.sachetsaarthi.alerts.domain.AlertStatus;
import in.sachetsaarthi.alerts.dto.AlertResponse;
import in.sachetsaarthi.alerts.service.AlertService;
import in.sachetsaarthi.common.error.ResourceNotFoundException;
import org.springframework.stereotype.Component;

import java.time.Instant;
import java.util.UUID;

@Component
public class AlertContextResolver {

    private final AlertService alertService;

    public AlertContextResolver(AlertService alertService) {
        this.alertService = alertService;
    }

    public AlertContext resolve(UUID alertId) {
        if (alertId == null) return null;
        AlertResponse a;
        try {
            a = alertService.getById(alertId);
        } catch (ResourceNotFoundException e) {
            return null; // caller handles not found via null + limitation
        }
        boolean expired = a.expired() || (a.expiryTime() != null && Instant.now().isAfter(a.expiryTime()));
        boolean cancelled = a.status() == AlertStatus.CANCELLED;
        String geoSummary = (a.areas() == null || a.areas().isEmpty()) ? null
                : a.areas().stream().map(x -> x.areaDescription()).filter(s -> s != null && !s.isBlank())
                        .reduce((x, y) -> x + "; " + y).orElse(null);

        return new AlertContext(
                a.id(),
                a.sender(),
                a.identifier(),
                a.event(),
                a.headline(),
                a.description(),
                a.instruction(),
                a.severity() == null ? null : a.severity().name(),
                a.urgency() == null ? null : a.urgency().name(),
                a.certainty() == null ? null : a.certainty().name(),
                a.effectiveTime(),
                a.expiryTime(),
                a.status() == null ? null : a.status().name(),
                expired,
                cancelled,
                geoSummary
        );
    }

    public boolean exists(UUID alertId) {
        if (alertId == null) return true;
        try {
            alertService.getById(alertId);
            return true;
        } catch (ResourceNotFoundException e) {
            return false;
        }
    }
}