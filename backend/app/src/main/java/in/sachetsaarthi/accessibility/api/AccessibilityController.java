package in.sachetsaarthi.accessibility.api;

import in.sachetsaarthi.accessibility.domain.AccessibilityEvaluationResult;
import in.sachetsaarthi.accessibility.domain.WcagStandard;
import in.sachetsaarthi.accessibility.service.AccessibilityService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.Map;

/**
 * REST controller for accessibility evaluation, readability verification, and WCAG standards.
 */
@RestController
@RequestMapping("/api/v1/accessibility")
public class AccessibilityController {

    private final AccessibilityService accessibilityService;

    public AccessibilityController(AccessibilityService accessibilityService) {
        this.accessibilityService = accessibilityService;
    }

    @PostMapping("/evaluate")
    public ResponseEntity<AccessibilityEvaluationResult> evaluate(@RequestBody Map<String, String> payload) {
        String text = payload.getOrDefault("text", "");
        AccessibilityEvaluationResult result = accessibilityService.evaluateText(text);
        return ResponseEntity.ok(result);
    }

    @GetMapping("/standards")
    public ResponseEntity<List<WcagStandard>> getStandards() {
        return ResponseEntity.ok(accessibilityService.getWcagComplianceStandards());
    }
}
