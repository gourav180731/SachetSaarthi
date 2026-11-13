package in.sachetsaarthi.conversation.repository;

import in.sachetsaarthi.conversation.domain.ConversationContextSummary;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;
import java.util.UUID;

@Repository
public interface ConversationContextRepository extends JpaRepository<ConversationContextSummary, UUID> {

    Optional<ConversationContextSummary> findByConversationId(UUID conversationId);

    void deleteByConversationId(UUID conversationId);
}
