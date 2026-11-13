package in.sachetsaarthi.conversation.repository;

import in.sachetsaarthi.conversation.domain.ConversationSession;
import in.sachetsaarthi.conversation.domain.ConversationStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.time.Instant;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface ConversationSessionRepository extends JpaRepository<ConversationSession, UUID> {

    Optional<ConversationSession> findByIdAndOwnerTokenHash(UUID id, String ownerTokenHash);

    List<ConversationSession> findByStatus(ConversationStatus status);

    List<ConversationSession> findByExpiresAtBeforeAndStatus(Instant now, ConversationStatus status);
}
