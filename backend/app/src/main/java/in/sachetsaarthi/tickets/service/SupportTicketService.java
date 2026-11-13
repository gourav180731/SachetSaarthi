package in.sachetsaarthi.tickets.service;

import in.sachetsaarthi.irs.domain.OperationalAuditEvent;
import in.sachetsaarthi.irs.repository.OperationalAuditEventRepository;
import in.sachetsaarthi.tickets.domain.*;
import in.sachetsaarthi.tickets.repository.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.*;

@Service
public class SupportTicketService {

    private final SupportTicketRepository ticketRepository;
    private final TicketInvestigationNoteRepository noteRepository;
    private final OperationalAuditEventRepository auditRepository;

    public SupportTicketService(SupportTicketRepository ticketRepository,
                                TicketInvestigationNoteRepository noteRepository,
                                OperationalAuditEventRepository auditRepository) {
        this.ticketRepository = ticketRepository;
        this.noteRepository = noteRepository;
        this.auditRepository = auditRepository;
    }

    @Transactional
    public SupportTicket createTicket(UUID conversationId, String citizenTokenHash, UUID incidentId,
                                      String questionText, String language, String queryCategory,
                                      TicketUrgency urgency, String aiAttemptedAnswer,
                                      EscalationReason escalationReason) {
        String ticketNumber = "TCK-" + (System.currentTimeMillis() % 10000000);
        SupportTicket ticket = new SupportTicket(
                UUID.randomUUID(), ticketNumber, conversationId, citizenTokenHash, incidentId,
                questionText, language, queryCategory, urgency, aiAttemptedAnswer,
                escalationReason, TicketStatus.OPEN
        );
        SupportTicket saved = ticketRepository.save(ticket);

        recordAudit(incidentId, "SUPPORT_TICKET_CREATED", "AI_SAFETY_ENGINE",
                "Created ticket " + ticketNumber + " (Reason: " + escalationReason + ", Urgency: " + urgency + ")");
        return saved;
    }

    @Transactional
    public SupportTicket assignOperator(UUID ticketId, String operatorName) {
        SupportTicket ticket = getTicketOrThrow(ticketId);
        ticket.setAssignedOperatorName(operatorName);
        ticket.setStatus(TicketStatus.ASSIGNED);
        ticket.setUpdatedAt(Instant.now());

        SupportTicket saved = ticketRepository.save(ticket);
        recordAudit(saved.getIncidentId(), "TICKET_ASSIGNED", operatorName,
                "Assigned ticket " + saved.getTicketNumber() + " to " + operatorName);
        return saved;
    }

    @Transactional
    public TicketInvestigationNote addNote(UUID ticketId, String operatorName, String noteText) {
        SupportTicket ticket = getTicketOrThrow(ticketId);
        if (ticket.getStatus() == TicketStatus.ASSIGNED || ticket.getStatus() == TicketStatus.OPEN) {
            ticket.setStatus(TicketStatus.INVESTIGATING);
            ticket.setUpdatedAt(Instant.now());
            ticketRepository.save(ticket);
        }

        TicketInvestigationNote note = new TicketInvestigationNote(UUID.randomUUID(), ticketId, operatorName, noteText);
        TicketInvestigationNote saved = noteRepository.save(note);

        recordAudit(ticket.getIncidentId(), "TICKET_NOTE_ADDED", operatorName,
                "Note added to " + ticket.getTicketNumber());
        return saved;
    }

    @Transactional
    public SupportTicket draftResponse(UUID ticketId, String operatorName, String responseText,
                                       String verificationSource, Instant validUntil) {
        SupportTicket ticket = getTicketOrThrow(ticketId);
        ticket.setAssignedOperatorName(operatorName);
        ticket.setOperatorResponseText(responseText);
        ticket.setVerificationSource(verificationSource);
        ticket.setValidUntil(validUntil != null ? validUntil : Instant.now().plusSeconds(86400));
        ticket.setStatus(TicketStatus.RESPONSE_DRAFTED);
        ticket.setUpdatedAt(Instant.now());

        SupportTicket saved = ticketRepository.save(ticket);
        recordAudit(saved.getIncidentId(), "TICKET_RESPONSE_DRAFTED", operatorName,
                "Drafted response for " + saved.getTicketNumber() + " (Source: " + verificationSource + ")");
        return saved;
    }

    @Transactional
    public SupportTicket verifyResponse(UUID ticketId, String approverName) {
        SupportTicket ticket = getTicketOrThrow(ticketId);
        ticket.setApprovedBy(approverName);
        ticket.setStatus(TicketStatus.VERIFIED);
        ticket.setUpdatedAt(Instant.now());

        SupportTicket saved = ticketRepository.save(ticket);
        recordAudit(saved.getIncidentId(), "TICKET_RESPONSE_VERIFIED", approverName,
                "Verified response for " + saved.getTicketNumber() + " by " + approverName);
        return saved;
    }

    @Transactional
    public SupportTicket markSentToCitizen(UUID ticketId, String actorName) {
        SupportTicket ticket = getTicketOrThrow(ticketId);
        ticket.setStatus(TicketStatus.SENT_TO_CITIZEN);
        ticket.setSentToCitizenAt(Instant.now());
        ticket.setUpdatedAt(Instant.now());

        SupportTicket saved = ticketRepository.save(ticket);
        recordAudit(saved.getIncidentId(), "TICKET_SENT_TO_CITIZEN", actorName,
                "Sent verified response for " + saved.getTicketNumber() + " to citizen");
        return saved;
    }

    @Transactional
    public SupportTicket closeTicket(UUID ticketId, String actorName) {
        SupportTicket ticket = getTicketOrThrow(ticketId);
        ticket.setStatus(TicketStatus.CLOSED);
        ticket.setClosedAt(Instant.now());
        ticket.setUpdatedAt(Instant.now());

        SupportTicket saved = ticketRepository.save(ticket);
        recordAudit(saved.getIncidentId(), "TICKET_CLOSED", actorName,
                "Closed ticket " + saved.getTicketNumber());
        return saved;
    }

    @Transactional
    public SupportTicket promoteToIncidentKnowledge(UUID ticketId, String actorName) {
        SupportTicket ticket = getTicketOrThrow(ticketId);
        ticket.setPromotedToIncidentKnowledge(true);
        ticket.setUpdatedAt(Instant.now());

        SupportTicket saved = ticketRepository.save(ticket);
        recordAudit(saved.getIncidentId(), "TICKET_PROMOTED_TO_KNOWLEDGE", actorName,
                "Marked ticket " + saved.getTicketNumber() + " as reusable incident knowledge");
        return saved;
    }

    @Transactional(readOnly = true)
    public List<SupportTicket> listTickets(UUID incidentId, TicketStatus status, TicketUrgency urgency) {
        if (incidentId != null && status != null) {
            return ticketRepository.findByIncidentIdAndStatus(incidentId, status);
        }
        if (incidentId != null) {
            return ticketRepository.findByIncidentId(incidentId);
        }
        if (status != null) {
            return ticketRepository.findByStatus(status);
        }
        if (urgency != null) {
            return ticketRepository.findByUrgency(urgency);
        }
        return ticketRepository.findTop50ByOrderByCreatedAtDesc();
    }

    @Transactional(readOnly = true)
    public Optional<SupportTicket> getTicket(UUID id) {
        return ticketRepository.findById(id);
    }

    @Transactional(readOnly = true)
    public Optional<SupportTicket> getTicketByNumber(String ticketNumber) {
        return ticketRepository.findByTicketNumber(ticketNumber);
    }

    @Transactional(readOnly = true)
    public List<SupportTicket> getTicketsByConversation(UUID conversationId) {
        return ticketRepository.findByConversationId(conversationId);
    }

    @Transactional(readOnly = true)
    public List<TicketInvestigationNote> getNotes(UUID ticketId) {
        return noteRepository.findByTicketIdOrderByCreatedAtAsc(ticketId);
    }

    private SupportTicket getTicketOrThrow(UUID id) {
        return ticketRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Support ticket not found: " + id));
    }

    private void recordAudit(UUID incidentId, String action, String actor, String details) {
        OperationalAuditEvent event = new OperationalAuditEvent(
                UUID.randomUUID(), incidentId, "HUMAN_SUPPORT", action,
                actor != null ? actor : "SYSTEM", "HUMAN_SUPPORT_OPERATOR",
                "SupportTicket", null, details, "127.0.0.1"
        );
        auditRepository.save(event);
    }
}
