package in.sachetsaarthi.admin.api;

import in.sachetsaarthi.admin.domain.AdminDashboardMetrics;
import in.sachetsaarthi.admin.service.AdminDashboardService;
import in.sachetsaarthi.knowledge.domain.KnowledgeDocument;
import in.sachetsaarthi.safety.domain.SafetyAuditLog;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.Map;
import java.util.UUID;

/**
 * REST controller for emergency operations administration, safety auditing, and knowledge approval.
 */
@RestController
@RequestMapping("/api/v1/admin")
public class AdminDashboardController {

    private final AdminDashboardService adminDashboardService;

    public AdminDashboardController(AdminDashboardService adminDashboardService) {
        this.adminDashboardService = adminDashboardService;
    }

    @GetMapping("/dashboard/metrics")
    public ResponseEntity<AdminDashboardMetrics> getMetrics() {
        return ResponseEntity.ok(adminDashboardService.getMetrics());
    }

    @GetMapping("/safety/logs")
    public ResponseEntity<List<SafetyAuditLog>> getSafetyLogs() {
        return ResponseEntity.ok(adminDashboardService.getRecentSafetyViolations());
    }

    @GetMapping("/knowledge/pending")
    public ResponseEntity<List<KnowledgeDocument>> getPendingKnowledge() {
        return ResponseEntity.ok(adminDashboardService.getPendingKnowledgeDocuments());
    }

    @PostMapping("/knowledge/{documentId}/approve")
    public ResponseEntity<Map<String, String>> approveKnowledge(
            @PathVariable UUID documentId,
            @RequestBody(required = false) Map<String, String> payload
    ) {
        String reviewer = resolveReviewer(payload);
        String reason = payload != null ? payload.getOrDefault("reason", "Approved by emergency administrator") : "Approved";
        String versionStr = payload != null ? payload.get("versionId") : null;
        UUID versionId = versionStr != null ? UUID.fromString(versionStr) : null;

        adminDashboardService.approveDocument(documentId, versionId, reviewer, reason);
        return ResponseEntity.ok(Map.of(
                "documentId", documentId.toString(),
                "status", "APPROVED",
                "reviewer", reviewer
        ));
    }

    @PostMapping("/knowledge/{documentId}/reject")
    public ResponseEntity<Map<String, String>> rejectKnowledge(
            @PathVariable UUID documentId,
            @RequestBody(required = false) Map<String, String> payload
    ) {
        String reviewer = resolveReviewer(payload);
        String reason = payload != null ? payload.getOrDefault("reason", "Rejected due to safety or validity policy") : "Rejected";
        String versionStr = payload != null ? payload.get("versionId") : null;
        UUID versionId = versionStr != null ? UUID.fromString(versionStr) : null;

        adminDashboardService.rejectDocument(documentId, versionId, reviewer, reason);
        return ResponseEntity.ok(Map.of(
                "documentId", documentId.toString(),
                "status", "REJECTED",
                "reviewer", reviewer,
                "reason", reason
        ));
    }

    private String resolveReviewer(Map<String, String> payload) {
        var auth = org.springframework.security.core.context.SecurityContextHolder.getContext().getAuthentication();
        if (auth != null && auth.isAuthenticated() && !"anonymousUser".equalsIgnoreCase(auth.getName())) {
            return auth.getName();
        }
        if (payload != null && payload.containsKey("reviewer") && !payload.get("reviewer").isBlank()) {
            return payload.get("reviewer");
        }
        return "admin";
    }
}
