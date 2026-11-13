package in.sachetsaarthi.tickets.repository;

import in.sachetsaarthi.tickets.domain.TicketInvestigationNote;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.UUID;

@Repository
public interface TicketInvestigationNoteRepository extends JpaRepository<TicketInvestigationNote, UUID> {
    List<TicketInvestigationNote> findByTicketIdOrderByCreatedAtAsc(UUID ticketId);
}
