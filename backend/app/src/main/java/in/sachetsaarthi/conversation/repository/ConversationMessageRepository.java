package in.sachetsaarthi.conversation.repository;

import in.sachetsaarthi.conversation.domain.ConversationMessage;
import in.sachetsaarthi.conversation.domain.MessageRole;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.UUID;

@Repository
public interface ConversationMessageRepository extends JpaRepository<ConversationMessage, UUID> {

    List<ConversationMessage> findByConversationIdOrderBySequenceNumberAsc(UUID conversationId);

    Page<ConversationMessage> findByConversationIdAndMessageRoleNotOrderBySequenceNumberAsc(
            UUID conversationId, MessageRole excludedRole, Pageable pageable);

    List<ConversationMessage> findTop10ByConversationIdOrderBySequenceNumberDesc(UUID conversationId);

    int countByConversationId(UUID conversationId);

    void deleteByConversationId(UUID conversationId);
}
