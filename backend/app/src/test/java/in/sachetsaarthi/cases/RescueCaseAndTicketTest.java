package in.sachetsaarthi.cases;

import in.sachetsaarthi.cases.domain.*;
import in.sachetsaarthi.cases.repository.*;
import in.sachetsaarthi.cases.service.RescueCaseService;
import in.sachetsaarthi.irs.repository.OperationalAuditEventRepository;
import in.sachetsaarthi.outcomes.domain.OfflineSyncRecord;
import in.sachetsaarthi.outcomes.domain.SyncStatus;
import in.sachetsaarthi.outcomes.repository.CitizenAssistanceOutcomeRepository;
import in.sachetsaarthi.outcomes.repository.OfflineSyncRecordRepository;
import in.sachetsaarthi.outcomes.service.OfflineSyncCoordinatorService;
import in.sachetsaarthi.outcomes.service.OutcomeEvaluationService;
import in.sachetsaarthi.tickets.domain.*;
import in.sachetsaarthi.tickets.repository.*;
import in.sachetsaarthi.tickets.service.SupportTicketService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.Instant;
import java.util.*;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class RescueCaseAndTicketTest {

    @Mock
    private RescueCaseRepository caseRepo;
    @Mock
    private CaseStatusHistoryRepository historyRepo;
    @Mock
    private CaseDispatchRecordRepository dispatchRepo;
    @Mock
    private OperationalAuditEventRepository auditRepo;

    @Mock
    private SupportTicketRepository ticketRepo;
    @Mock
    private TicketInvestigationNoteRepository noteRepo;

    @Mock
    private OfflineSyncRecordRepository syncRepo;
    @Mock
    private CitizenAssistanceOutcomeRepository outcomeRepo;

    private RescueCaseService caseService;
    private SupportTicketService ticketService;
    private OfflineSyncCoordinatorService syncService;
    private OutcomeEvaluationService outcomeService;

    @BeforeEach
    void setUp() {
        caseService = new RescueCaseService(caseRepo, historyRepo, dispatchRepo, auditRepo);
        ticketService = new SupportTicketService(ticketRepo, noteRepo, auditRepo);
        syncService = new OfflineSyncCoordinatorService(syncRepo, caseService);
        outcomeService = new OutcomeEvaluationService(outcomeRepo, caseRepo, ticketRepo, auditRepo);
    }

    @Test
    @DisplayName("Distress report assigns CRITICAL priority to trapped person with vulnerable details")
    void reportDistressAssignsPriority() {
        RescueCase c = new RescueCase();
        c.setCategory(CaseCategory.TRAPPED_PERSON);
        c.setVulnerablePeopleDetails("Elderly couple with limited mobility");
        c.setAffectedPeopleCount(2);
        c.setDescription("Water level reached first floor");
        c.setLocationAddress("Ward 4, Supaul");

        when(caseRepo.save(any(RescueCase.class))).thenAnswer(i -> i.getArgument(0));

        RescueCase saved = caseService.reportDistress(c, "CITIZEN");

        assertThat(saved.getStatus()).isEqualTo(CaseStatus.RECEIVED);
        assertThat(saved.getPriority()).isEqualTo(CasePriority.CRITICAL);
        assertThat(saved.getCaseNumber()).startsWith("CASE-");
        verify(caseRepo).save(any(RescueCase.class));
        verify(historyRepo).save(any(CaseStatusHistory.class));
    }

    @Test
    @DisplayName("Executes rescue dispatch and updates case status to DISPATCHED")
    void recordsDispatchAccountability() {
        UUID caseId = UUID.randomUUID();
        RescueCase c = new RescueCase();
        c.setId(caseId);
        c.setCaseNumber("CASE-123456");
        c.setStatus(CaseStatus.ASSIGNED);

        when(caseRepo.findById(caseId)).thenReturn(Optional.of(c));
        when(dispatchRepo.save(any(CaseDispatchRecord.class))).thenAnswer(i -> i.getArgument(0));
        when(caseRepo.save(any(RescueCase.class))).thenAnswer(i -> i.getArgument(0));

        CaseDispatchRecord dispatch = caseService.recordDispatch(
                caseId, UUID.randomUUID(), "NDRF Team 1", "Insp. Ajay Singh",
                "9876543210", "1 Inflatable Motor Boat, 6 Life Vests",
                "OPERATIONS_SECTION_CHIEF", "Immediate deployment to flood breach"
        );

        assertThat(dispatch).isNotNull();
        assertThat(dispatch.getTeamName()).isEqualTo("NDRF Team 1");
        assertThat(c.getStatus()).isEqualTo(CaseStatus.DISPATCHED);
        assertThat(c.getDispatchedAt()).isNotNull();
        verify(dispatchRepo).save(any(CaseDispatchRecord.class));
    }

    @Test
    @DisplayName("Support ticket progresses through drafting, verification and citizen delivery")
    void supportTicketLifecycle() {
        UUID ticketId = UUID.randomUUID();
        SupportTicket ticket = new SupportTicket(
                ticketId, "TCK-999", null, null, null,
                "Is the bridge at NH-27 safe?", "en", "ROAD_STATUS",
                TicketUrgency.HIGH, "Avoid waterlogged roads",
                EscalationReason.UNKNOWN_ROAD_STATUS, TicketStatus.OPEN
        );

        when(ticketRepo.findById(ticketId)).thenReturn(Optional.of(ticket));
        when(ticketRepo.save(any(SupportTicket.class))).thenAnswer(i -> i.getArgument(0));

        // 1. Assign
        SupportTicket assigned = ticketService.assignOperator(ticketId, "Operator Anita");
        assertThat(assigned.getStatus()).isEqualTo(TicketStatus.ASSIGNED);
        assertThat(assigned.getAssignedOperatorName()).isEqualTo("Operator Anita");

        // 2. Draft response
        SupportTicket drafted = ticketService.draftResponse(
                ticketId, "Operator Anita",
                "NH-27 bridge is closed at km 42 due to approach road scouring. Use SH-56 diversion.",
                "Executive Engineer, NHAI Purnia",
                Instant.now().plusSeconds(86400)
        );
        assertThat(drafted.getStatus()).isEqualTo(TicketStatus.RESPONSE_DRAFTED);

        // 3. Verify
        SupportTicket verified = ticketService.verifyResponse(ticketId, "Operations Section Chief");
        assertThat(verified.getStatus()).isEqualTo(TicketStatus.VERIFIED);
        assertThat(verified.getApprovedBy()).isEqualTo("Operations Section Chief");

        // 4. Mark sent
        SupportTicket sent = ticketService.markSentToCitizen(ticketId, "Operator Anita");
        assertThat(sent.getStatus()).isEqualTo(TicketStatus.SENT_TO_CITIZEN);
        assertThat(sent.getSentToCitizenAt()).isNotNull();
    }

    @Test
    @DisplayName("Offline sync guarantees idempotency and duplicate deduplication")
    void offlineSyncIdempotency() {
        String key = "IDEMPOTENT-DEV1-REQ-001";
        UUID existingId = UUID.randomUUID();

        OfflineSyncRecord existing = new OfflineSyncRecord(
                UUID.randomUUID(), "DEVICE-A", key, "DISTRESS_CASE",
                Instant.now(), SyncStatus.ACKNOWLEDGED, existingId, null
        );

        when(syncRepo.findByIdempotencyKey(key)).thenReturn(Optional.of(existing));

        OfflineSyncCoordinatorService.SyncResult result = syncService.syncOfflineDistressCase(
                "DEVICE-A", key, Instant.now(), new RescueCase()
        );

        assertThat(result.status()).isEqualTo(SyncStatus.ACKNOWLEDGED);
        assertThat(result.serverAssignedId()).isEqualTo(existingId);
        assertThat(result.message()).contains("Duplicate request recognized");
        verify(caseRepo, never()).save(any());
    }

    @Test
    @DisplayName("Calculates real operational metrics across cases and feedback")
    void operationalMetricsCalculation() {
        UUID incId = UUID.randomUUID();
        RescueCase c1 = new RescueCase();
        c1.setStatus(CaseStatus.RESOLVED);
        c1.setReportedAt(Instant.now().minusSeconds(3600));
        c1.setAcknowledgedAt(Instant.now().minusSeconds(3300)); // 5 mins
        c1.setDispatchedAt(Instant.now().minusSeconds(2700)); // 15 mins
        c1.setResolvedAt(Instant.now().minusSeconds(600)); // 50 mins

        when(caseRepo.findByIncidentId(incId)).thenReturn(List.of(c1));
        when(outcomeRepo.findByIncidentId(incId)).thenReturn(List.of());
        when(ticketRepo.findByIncidentId(incId)).thenReturn(List.of());
        when(ticketRepo.findByIncidentIdAndStatus(incId, TicketStatus.CLOSED)).thenReturn(List.of());

        Map<String, Object> metrics = outcomeService.calculateOperationalMetrics(incId);

        assertThat(metrics.get("totalCases")).isEqualTo(1L);
        assertThat(metrics.get("resolvedCases")).isEqualTo(1L);
        assertThat(metrics.get("averageTimeToAcknowledgeMinutes")).isEqualTo(5.0);
        assertThat(metrics.get("averageTimeToDispatchMinutes")).isEqualTo(15.0);
        assertThat(metrics.get("averageTimeToResolveMinutes")).isEqualTo(50.0);
    }
}
