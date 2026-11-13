package in.sachetsaarthi.alerts.service;

import in.sachetsaarthi.alerts.domain.Alert;
import in.sachetsaarthi.alerts.domain.AlertHistory;
import in.sachetsaarthi.alerts.domain.AlertStatus;
import in.sachetsaarthi.alerts.repository.AlertHistoryRepository;
import in.sachetsaarthi.common.error.ValidationException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.EnumMap;
import java.util.EnumSet;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

/**
 * Enforces the alert lifecycle state machine and records immutable history.
 * See docs/alerts/ALERT_LIFECYCLE.md.
 */
@Service
public class AlertLifecycleService {

    private static final Map<AlertStatus, Set<AlertStatus>> ALLOWED_TRANSITIONS = new EnumMap<>(AlertStatus.class);

    static {
        ALLOWED_TRANSITIONS.put(AlertStatus.DRAFT, EnumSet.of(AlertStatus.VALIDATED, AlertStatus.ACTIVE, AlertStatus.CANCELLED));
        ALLOWED_TRANSITIONS.put(AlertStatus.VALIDATED, EnumSet.of(AlertStatus.ACTIVE, AlertStatus.CANCELLED));
        ALLOWED_TRANSITIONS.put(AlertStatus.ACTIVE, EnumSet.of(AlertStatus.UPDATED, AlertStatus.CANCELLED, AlertStatus.EXPIRED));
        ALLOWED_TRANSITIONS.put(AlertStatus.UPDATED, EnumSet.of(AlertStatus.ACTIVE, AlertStatus.CANCELLED, AlertStatus.EXPIRED));
        ALLOWED_TRANSITIONS.put(AlertStatus.CANCELLED, EnumSet.noneOf(AlertStatus.class));
        ALLOWED_TRANSITIONS.put(AlertStatus.EXPIRED, EnumSet.noneOf(AlertStatus.class));
    }

    private final AlertHistoryRepository historyRepository;

    public AlertLifecycleService(AlertHistoryRepository historyRepository) {
        this.historyRepository = historyRepository;
    }

    /** Validates that a transition is permitted by the state machine. */
    public void assertTransitionAllowed(AlertStatus from, AlertStatus to) {
        if (from == null) {
            return; // initial state
        }
        Set<AlertStatus> allowed = ALLOWED_TRANSITIONS.getOrDefault(from, EnumSet.noneOf(AlertStatus.class));
        if (!allowed.contains(to)) {
            throw new ValidationException("Invalid alert status transition: " + from + " -> " + to);
        }
    }

    /** Records a transition in immutable history. */
    @Transactional
    public void record(Alert alert, AlertStatus from, AlertStatus to, String actor, String reason) {
        AlertHistory history = new AlertHistory(UUID.randomUUID(), alert.getId(), from, to, actor, reason);
        historyRepository.save(history);
    }
}
