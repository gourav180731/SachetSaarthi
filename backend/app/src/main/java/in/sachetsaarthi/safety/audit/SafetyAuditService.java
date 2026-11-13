package in.sachetsaarthi.safety.audit;

import in.sachetsaarthi.safety.domain.SafetyAuditLog;
import in.sachetsaarthi.safety.domain.SafetyEvaluationResult;
import in.sachetsaarthi.safety.repository.SafetyAuditLogRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.util.UUID;
import java.util.stream.Collectors;

/**
 * Service for persisting non-sensitive safety evaluation audit records.
 */
@Service
public class SafetyAuditService {

    private static final Logger log = LoggerFactory.getLogger(SafetyAuditService.class);

    private final SafetyAuditLogRepository repository;

    public SafetyAuditService(SafetyAuditLogRepository repository) {
        this.repository = repository;
    }

    public void logEvaluation(UUID conversationId, SafetyEvaluationResult result, long latencyMs) {
        try {
            String violationsStr = result.violations().isEmpty() ? null
                    : result.violations().stream().map(Enum::name).collect(Collectors.joining(","));
            String reasonsStr = result.violationReasons().isEmpty() ? null
                    : String.join(" | ", result.violationReasons());

            SafetyAuditLog auditLog = new SafetyAuditLog(
                    conversationId,
                    result.category().name(),
                    result.riskLevel().name(),
                    result.approved(),
                    violationsStr,
                    reasonsStr,
                    result.requiresEscalation(),
                    result.requiresEscalation() ? "OFFICIAL_HELPLINE" : null,
                    latencyMs
            );

            repository.save(auditLog);
            log.info("Safety evaluation logged: category={}, risk={}, approved={}, violationsCount={}, latencyMs={}",
                    result.category(), result.riskLevel(), result.approved(), result.violations().size(), latencyMs);
        } catch (Exception e) {
            log.error("Failed to persist safety audit record: conversationId={}, error={}", conversationId, e.getMessage());
        }
    }
}
