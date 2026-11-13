package in.sachetsaarthi.ai.api;

import in.sachetsaarthi.ai.dto.AskRequest;
import in.sachetsaarthi.ai.dto.AskResponse;
import in.sachetsaarthi.ai.generation.RagOrchestrator;
import in.sachetsaarthi.ai.llm.LlmService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/ai")
@Tag(name = "AI", description = "AI-powered RAG response engine")
public class AiController {

    private final RagOrchestrator orchestrator;
    private final LlmService llmService;

    public AiController(RagOrchestrator orchestrator, LlmService llmService) {
        this.orchestrator = orchestrator;
        this.llmService = llmService;
    }

    @PostMapping("/ask")
    @Operation(summary = "Ask an emergency assistance question")
    public ResponseEntity<AskResponse> ask(@Valid @RequestBody AskRequest request) {
        AskResponse response = orchestrator.ask(request.question(), request.alertId(), request.preferredLanguage());
        return ResponseEntity.ok(response);
    }

    @GetMapping("/health")
    @Operation(summary = "AI subsystem health")
    public Map<String, Object> health() {
        return Map.of("status", "UP", "providerAvailable", llmService.isAvailable());
    }

    @GetMapping("/providers/status")
    @Operation(summary = "LLM provider status (no secrets)")
    public Map<String, Object> providerStatus() {
        return Map.of(
                "available", llmService.isAvailable(),
                "provider", llmService.descriptor().provider(),
                "model", llmService.descriptor().model()
        );
    }
}