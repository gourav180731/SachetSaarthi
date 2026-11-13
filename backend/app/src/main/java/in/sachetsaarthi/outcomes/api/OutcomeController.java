package in.sachetsaarthi.outcomes.api;

import in.sachetsaarthi.outcomes.domain.CitizenAssistanceOutcome;
import in.sachetsaarthi.outcomes.service.OutcomeEvaluationService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/outcomes")
@CrossOrigin(origins = "*")
public class OutcomeController {

    private final OutcomeEvaluationService outcomeService;

    public OutcomeController(OutcomeEvaluationService outcomeService) {
        this.outcomeService = outcomeService;
    }

    @PostMapping
    public ResponseEntity<CitizenAssistanceOutcome> recordOutcome(@RequestBody RecordOutcomeRequest request) {
        CitizenAssistanceOutcome outcome = outcomeService.recordOutcome(
                request.caseId(),
                request.conversationId(),
                request.incidentId(),
                request.assistanceReceived() != null ? request.assistanceReceived() : false,
                request.rating(),
                request.useful() != null ? request.useful() : true,
                request.understandable() != null ? request.understandable() : true,
                request.feedback(),
                request.recordedBy() != null ? request.recordedBy() : "CITIZEN"
        );
        return ResponseEntity.status(HttpStatus.CREATED).body(outcome);
    }

    @GetMapping("/metrics")
    public ResponseEntity<Map<String, Object>> getMetrics(@RequestParam(required = false) UUID incidentId) {
        return ResponseEntity.ok(outcomeService.calculateOperationalMetrics(incidentId));
    }

    public record RecordOutcomeRequest(
            UUID caseId,
            UUID conversationId,
            UUID incidentId,
            Boolean assistanceReceived,
            Integer rating,
            Boolean useful,
            Boolean understandable,
            String feedback,
            String recordedBy
    ) {}
}
