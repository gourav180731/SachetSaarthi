package in.sachetsaarthi.tickets.api;

import in.sachetsaarthi.tickets.domain.*;
import in.sachetsaarthi.tickets.service.SupportTicketService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.Instant;
import java.util.List;
import java.util.Map;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/tickets")
@CrossOrigin(origins = "*")
public class SupportTicketController {

    private final SupportTicketService ticketService;

    public SupportTicketController(SupportTicketService ticketService) {
        this.ticketService = ticketService;
    }

    @GetMapping
    public ResponseEntity<List<SupportTicket>> listTickets(
            @RequestParam(required = false) UUID incidentId,
            @RequestParam(required = false) TicketStatus status,
            @RequestParam(required = false) TicketUrgency urgency) {
        return ResponseEntity.ok(ticketService.listTickets(incidentId, status, urgency));
    }

    @GetMapping("/{id}")
    public ResponseEntity<SupportTicket> getTicket(@PathVariable UUID id) {
        return ticketService.getTicket(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @GetMapping("/number/{ticketNumber}")
    public ResponseEntity<SupportTicket> getTicketByNumber(@PathVariable String ticketNumber) {
        return ticketService.getTicketByNumber(ticketNumber)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @GetMapping("/conversation/{conversationId}")
    public ResponseEntity<List<SupportTicket>> getTicketsByConversation(@PathVariable UUID conversationId) {
        return ResponseEntity.ok(ticketService.getTicketsByConversation(conversationId));
    }

    @PostMapping
    public ResponseEntity<SupportTicket> createTicket(@RequestBody CreateTicketRequest request) {
        SupportTicket ticket = ticketService.createTicket(
                request.conversationId(),
                request.citizenTokenHash(),
                request.incidentId(),
                request.questionText(),
                request.language(),
                request.queryCategory(),
                request.urgency(),
                request.aiAttemptedAnswer(),
                request.escalationReason()
        );
        return ResponseEntity.status(HttpStatus.CREATED).body(ticket);
    }

    @PostMapping("/{id}/assign")
    public ResponseEntity<SupportTicket> assignOperator(
            @PathVariable UUID id,
            @RequestBody Map<String, String> payload) {
        String operatorName = payload.getOrDefault("operatorName", "OPERATOR");
        return ResponseEntity.ok(ticketService.assignOperator(id, operatorName));
    }

    @PostMapping("/{id}/notes")
    public ResponseEntity<TicketInvestigationNote> addNote(
            @PathVariable UUID id,
            @RequestBody AddNoteRequest request) {
        TicketInvestigationNote note = ticketService.addNote(id, request.operatorName(), request.noteText());
        return ResponseEntity.status(HttpStatus.CREATED).body(note);
    }

    @GetMapping("/{id}/notes")
    public ResponseEntity<List<TicketInvestigationNote>> getNotes(@PathVariable UUID id) {
        return ResponseEntity.ok(ticketService.getNotes(id));
    }

    @PostMapping("/{id}/draft-response")
    public ResponseEntity<SupportTicket> draftResponse(
            @PathVariable UUID id,
            @RequestBody DraftResponseRequest request) {
        SupportTicket ticket = ticketService.draftResponse(
                id,
                request.operatorName(),
                request.responseText(),
                request.verificationSource(),
                request.validUntil()
        );
        return ResponseEntity.ok(ticket);
    }

    @PostMapping("/{id}/verify")
    public ResponseEntity<SupportTicket> verifyResponse(
            @PathVariable UUID id,
            @RequestBody Map<String, String> payload) {
        String approverName = payload.getOrDefault("approverName", "SUPERVISOR");
        return ResponseEntity.ok(ticketService.verifyResponse(id, approverName));
    }

    @PostMapping("/{id}/send")
    public ResponseEntity<SupportTicket> sendToCitizen(
            @PathVariable UUID id,
            @RequestBody Map<String, String> payload) {
        String actorName = payload.getOrDefault("actorName", "OPERATOR");
        return ResponseEntity.ok(ticketService.markSentToCitizen(id, actorName));
    }

    @PostMapping("/{id}/close")
    public ResponseEntity<SupportTicket> closeTicket(
            @PathVariable UUID id,
            @RequestBody Map<String, String> payload) {
        String actorName = payload.getOrDefault("actorName", "OPERATOR");
        return ResponseEntity.ok(ticketService.closeTicket(id, actorName));
    }

    @PostMapping("/{id}/promote")
    public ResponseEntity<SupportTicket> promoteToKnowledge(
            @PathVariable UUID id,
            @RequestBody Map<String, String> payload) {
        String actorName = payload.getOrDefault("actorName", "OPERATOR");
        return ResponseEntity.ok(ticketService.promoteToIncidentKnowledge(id, actorName));
    }

    public record CreateTicketRequest(
            UUID conversationId,
            String citizenTokenHash,
            UUID incidentId,
            String questionText,
            String language,
            String queryCategory,
            TicketUrgency urgency,
            String aiAttemptedAnswer,
            EscalationReason escalationReason
    ) {}

    public record AddNoteRequest(
            String operatorName,
            String noteText
    ) {}

    public record DraftResponseRequest(
            String operatorName,
            String responseText,
            String verificationSource,
            Instant validUntil
    ) {}
}
