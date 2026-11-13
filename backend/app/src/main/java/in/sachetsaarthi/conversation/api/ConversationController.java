package in.sachetsaarthi.conversation.api;

import in.sachetsaarthi.conversation.application.ConversationOwnershipService;
import in.sachetsaarthi.conversation.application.ConversationService;
import in.sachetsaarthi.conversation.dto.ConversationDetailsResponse;
import in.sachetsaarthi.conversation.dto.ConversationMessageResponse;
import in.sachetsaarthi.conversation.dto.CreateConversationRequest;
import in.sachetsaarthi.conversation.dto.CreateConversationResponse;
import in.sachetsaarthi.conversation.dto.MessageHistoryResponse;
import in.sachetsaarthi.conversation.dto.SendMessageRequest;
import in.sachetsaarthi.conversation.dto.UpdateLanguageRequest;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.UUID;

@RestController
@RequestMapping("/api/v1/conversations")
@Tag(name = "Conversation Engine", description = "Multi-turn emergency dialogue sessions")
public class ConversationController {

    private final ConversationService conversationService;

    public ConversationController(ConversationService conversationService) {
        this.conversationService = conversationService;
    }

    @PostMapping
    @Operation(summary = "Start a new conversation session")
    public ResponseEntity<CreateConversationResponse> createConversation(
            @RequestBody(required = false) CreateConversationRequest request) {
        CreateConversationResponse response = conversationService.createConversation(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @PostMapping("/{conversationId}/messages")
    @Operation(summary = "Send a message within an existing conversation")
    public ResponseEntity<ConversationMessageResponse> sendMessage(
            @PathVariable UUID conversationId,
            @RequestHeader(value = ConversationOwnershipService.TOKEN_HEADER, required = false) String token,
            @Valid @RequestBody SendMessageRequest request) {
        ConversationMessageResponse response = conversationService.sendMessage(conversationId, token, request);
        return ResponseEntity.ok(response);
    }

    @GetMapping("/{conversationId}/messages")
    @Operation(summary = "Retrieve paginated message history for a conversation")
    public ResponseEntity<Page<MessageHistoryResponse>> getMessages(
            @PathVariable UUID conversationId,
            @RequestHeader(value = ConversationOwnershipService.TOKEN_HEADER, required = false) String token,
            @PageableDefault(size = 20, sort = "sequenceNumber", direction = Sort.Direction.ASC) Pageable pageable) {
        Page<MessageHistoryResponse> history = conversationService.getMessages(conversationId, token, pageable);
        return ResponseEntity.ok(history);
    }

    @GetMapping("/{conversationId}")
    @Operation(summary = "Get conversation details and status")
    public ResponseEntity<ConversationDetailsResponse> getConversation(
            @PathVariable UUID conversationId,
            @RequestHeader(value = ConversationOwnershipService.TOKEN_HEADER, required = false) String token) {
        ConversationDetailsResponse details = conversationService.getConversation(conversationId, token);
        return ResponseEntity.ok(details);
    }

    @PostMapping("/{conversationId}/close")
    @Operation(summary = "Close an active conversation session")
    public ResponseEntity<ConversationDetailsResponse> closeConversation(
            @PathVariable UUID conversationId,
            @RequestHeader(value = ConversationOwnershipService.TOKEN_HEADER, required = false) String token) {
        ConversationDetailsResponse closed = conversationService.closeConversation(conversationId, token);
        return ResponseEntity.ok(closed);
    }

    @PatchMapping("/{conversationId}/language")
    @Operation(summary = "Update conversation preferred language")
    public ResponseEntity<ConversationDetailsResponse> updateLanguage(
            @PathVariable UUID conversationId,
            @RequestHeader(value = ConversationOwnershipService.TOKEN_HEADER, required = false) String token,
            @Valid @RequestBody UpdateLanguageRequest request) {
        ConversationDetailsResponse updated = conversationService.updateLanguage(conversationId, token, request);
        return ResponseEntity.ok(updated);
    }

    @DeleteMapping("/{conversationId}")
    @Operation(summary = "Delete conversation session and all messages")
    public ResponseEntity<Void> deleteConversation(
            @PathVariable UUID conversationId,
            @RequestHeader(value = ConversationOwnershipService.TOKEN_HEADER, required = false) String token) {
        conversationService.deleteConversation(conversationId, token);
        return ResponseEntity.noContent().build();
    }
}
