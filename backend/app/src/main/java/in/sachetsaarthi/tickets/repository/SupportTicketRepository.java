package in.sachetsaarthi.tickets.repository;

import in.sachetsaarthi.tickets.domain.SupportTicket;
import in.sachetsaarthi.tickets.domain.TicketStatus;
import in.sachetsaarthi.tickets.domain.TicketUrgency;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface SupportTicketRepository extends JpaRepository<SupportTicket, UUID> {
    Optional<SupportTicket> findByTicketNumber(String ticketNumber);
    List<SupportTicket> findByIncidentId(UUID incidentId);
    List<SupportTicket> findByIncidentIdAndStatus(UUID incidentId, TicketStatus status);
    List<SupportTicket> findByStatus(TicketStatus status);
    List<SupportTicket> findByUrgency(TicketUrgency urgency);
    List<SupportTicket> findByConversationId(UUID conversationId);
    List<SupportTicket> findTop50ByOrderByCreatedAtDesc();
}
