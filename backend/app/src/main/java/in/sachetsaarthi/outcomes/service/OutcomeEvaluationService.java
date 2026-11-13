package in.sachetsaarthi.outcomes.service;

import in.sachetsaarthi.cases.domain.CaseStatus;
import in.sachetsaarthi.cases.domain.RescueCase;
import in.sachetsaarthi.cases.repository.RescueCaseRepository;
import in.sachetsaarthi.irs.domain.OperationalAuditEvent;
import in.sachetsaarthi.irs.repository.OperationalAuditEventRepository;
import in.sachetsaarthi.outcomes.domain.CitizenAssistanceOutcome;
import in.sachetsaarthi.outcomes.repository.CitizenAssistanceOutcomeRepository;
import in.sachetsaarthi.tickets.domain.TicketStatus;
import in.sachetsaarthi.tickets.repository.SupportTicketRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Duration;
import java.time.Instant;
import java.util.*;

@Service
public class OutcomeEvaluationService {

    private final CitizenAssistanceOutcomeRepository outcomeRepository;
    private final RescueCaseRepository caseRepository;
    private final SupportTicketRepository ticketRepository;
    private final OperationalAuditEventRepository auditRepository;

    public OutcomeEvaluationService(CitizenAssistanceOutcomeRepository outcomeRepository,
                                    RescueCaseRepository caseRepository,
                                    SupportTicketRepository ticketRepository,
                                    OperationalAuditEventRepository auditRepository) {
        this.outcomeRepository = outcomeRepository;
        this.caseRepository = caseRepository;
        this.ticketRepository = ticketRepository;
        this.auditRepository = auditRepository;
    }

    @Transactional
    public CitizenAssistanceOutcome recordOutcome(UUID caseId, UUID conversationId, UUID incidentId,
                                                  boolean assistanceReceived, Integer rating,
                                                  boolean useful, boolean understandable,
                                                  String feedback, String recordedBy) {
        CitizenAssistanceOutcome outcome = new CitizenAssistanceOutcome(
                UUID.randomUUID(), caseId, conversationId, incidentId,
                assistanceReceived, rating, useful, understandable,
                feedback, recordedBy != null ? recordedBy : "CITIZEN"
        );
        CitizenAssistanceOutcome saved = outcomeRepository.save(outcome);

        recordAudit(incidentId, "CITIZEN_FEEDBACK_RECORDED", recordedBy,
                "Assistance received: " + assistanceReceived + ", Rating: " + rating + "★");
        return saved;
    }

    @Transactional(readOnly = true)
    public Map<String, Object> calculateOperationalMetrics(UUID incidentId) {
        List<RescueCase> cases = incidentId != null
                ? caseRepository.findByIncidentId(incidentId)
                : caseRepository.findAll();

        List<CitizenAssistanceOutcome> outcomes = incidentId != null
                ? outcomeRepository.findByIncidentId(incidentId)
                : outcomeRepository.findAll();

        long totalCases = cases.size();
        long resolvedCases = cases.stream().filter(c -> c.getStatus() == CaseStatus.RESOLVED).count();
        long activeCases = cases.stream().filter(c -> c.getStatus() != CaseStatus.RESOLVED && c.getStatus() != CaseStatus.CANCELLED).count();
        long dispatchedCases = cases.stream().filter(c -> c.getDispatchedAt() != null).count();

        // Calculate Average times in minutes
        double avgAckMins = cases.stream()
                .filter(c -> c.getReportedAt() != null && c.getAcknowledgedAt() != null)
                .mapToLong(c -> Duration.between(c.getReportedAt(), c.getAcknowledgedAt()).toMinutes())
                .average().orElse(0.0);

        double avgDispatchMins = cases.stream()
                .filter(c -> c.getReportedAt() != null && c.getDispatchedAt() != null)
                .mapToLong(c -> Duration.between(c.getReportedAt(), c.getDispatchedAt()).toMinutes())
                .average().orElse(0.0);

        double avgResolveMins = cases.stream()
                .filter(c -> c.getReportedAt() != null && c.getResolvedAt() != null)
                .mapToLong(c -> Duration.between(c.getReportedAt(), c.getResolvedAt()).toMinutes())
                .average().orElse(0.0);

        long totalOutcomes = outcomes.size();
        long assistanceConfirmed = outcomes.stream().filter(CitizenAssistanceOutcome::isAssistanceReceived).count();
        double assistanceRate = totalOutcomes > 0 ? (double) assistanceConfirmed / totalOutcomes * 100.0 : 0.0;

        double avgRating = outcomes.stream()
                .filter(o -> o.getOutcomeRating() != null)
                .mapToInt(CitizenAssistanceOutcome::getOutcomeRating)
                .average().orElse(0.0);

        long usefulCount = outcomes.stream().filter(CitizenAssistanceOutcome::isWasInformationUseful).count();
        double usefulRate = totalOutcomes > 0 ? (double) usefulCount / totalOutcomes * 100.0 : 100.0;

        long understandableCount = outcomes.stream().filter(CitizenAssistanceOutcome::isWasAnswerUnderstandable).count();
        double understandableRate = totalOutcomes > 0 ? (double) understandableCount / totalOutcomes * 100.0 : 100.0;

        long totalTickets = incidentId != null
                ? ticketRepository.findByIncidentId(incidentId).size()
                : ticketRepository.count();

        long resolvedTickets = incidentId != null
                ? ticketRepository.findByIncidentIdAndStatus(incidentId, TicketStatus.CLOSED).size()
                : ticketRepository.findByStatus(TicketStatus.CLOSED).size();

        Map<String, Object> metrics = new LinkedHashMap<>();
        metrics.put("totalCases", totalCases);
        metrics.put("activeCases", activeCases);
        metrics.put("dispatchedCases", dispatchedCases);
        metrics.put("resolvedCases", resolvedCases);
        metrics.put("totalOutcomesRecorded", totalOutcomes);
        metrics.put("assistanceConfirmedCount", assistanceConfirmed);
        metrics.put("assistanceRatePercentage", Math.round(assistanceRate * 10.0) / 10.0);
        metrics.put("averageRating", Math.round(avgRating * 10.0) / 10.0);
        metrics.put("usefulRatePercentage", Math.round(usefulRate * 10.0) / 10.0);
        metrics.put("understandableRatePercentage", Math.round(understandableRate * 10.0) / 10.0);
        metrics.put("averageTimeToAcknowledgeMinutes", Math.round(avgAckMins * 10.0) / 10.0);
        metrics.put("averageTimeToDispatchMinutes", Math.round(avgDispatchMins * 10.0) / 10.0);
        metrics.put("averageTimeToResolveMinutes", Math.round(avgResolveMins * 10.0) / 10.0);
        metrics.put("totalSupportTickets", totalTickets);
        metrics.put("resolvedSupportTickets", resolvedTickets);

        return metrics;
    }

    private void recordAudit(UUID incidentId, String action, String actor, String details) {
        OperationalAuditEvent event = new OperationalAuditEvent(
                UUID.randomUUID(), incidentId, "OUTCOMES_EVALUATION", action,
                actor != null ? actor : "CITIZEN", "CITIZEN",
                "CitizenAssistanceOutcome", null, details, "127.0.0.1"
        );
        auditRepository.save(event);
    }
}
