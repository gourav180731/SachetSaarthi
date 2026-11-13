package in.sachetsaarthi.safety;

import in.sachetsaarthi.safety.audit.SafetyAuditService;
import in.sachetsaarthi.safety.classifier.EmergencyRiskClassifier;
import in.sachetsaarthi.safety.domain.*;
import in.sachetsaarthi.safety.escalation.EmergencyEscalationService;
import in.sachetsaarthi.safety.fallback.SafeResponseFallback;
import in.sachetsaarthi.safety.repository.SafetyAuditLogRepository;
import in.sachetsaarthi.safety.rules.DangerousPhysicalAdviceRule;
import in.sachetsaarthi.safety.rules.SafetyRule;
import in.sachetsaarthi.safety.rules.SafetyRuleEvaluator;
import in.sachetsaarthi.safety.rules.SafetyRuleRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;

import java.util.Collections;
import java.util.List;
import java.util.Set;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;

class EmergencySafetyEngineTest {

    private EmergencySafetyEngine safetyEngine;
    private SafetyAuditLogRepository auditRepo;

    @BeforeEach
    void setUp() {
        auditRepo = Mockito.mock(SafetyAuditLogRepository.class);
        SafetyAuditService auditService = new SafetyAuditService(auditRepo);
        EmergencyRiskClassifier riskClassifier = new EmergencyRiskClassifier();
        EmergencyEscalationService escalationService = new EmergencyEscalationService();
        SafeResponseFallback fallback = new SafeResponseFallback();

        List<SafetyRule> rules = List.of(new DangerousPhysicalAdviceRule());
        SafetyRuleEvaluator evaluator = new SafetyRuleEvaluator(new SafetyRuleRepository(rules));

        safetyEngine = new EmergencySafetyEngine(
                riskClassifier, evaluator, escalationService, fallback, auditService
        );
    }

    @Test
    @DisplayName("Approves safe response and appends escalation helpline when in IMMEDIATE_DANGER")
    void approvesSafeResponseWithEscalation() {
        SafetyContext ctx = new SafetyContext(
                UUID.randomUUID(), "Water is entering our home rapidly!", "Move to the highest floor immediately.",
                "en", EmergencyCategory.FLOOD, "Actual", "Immediate", "Extreme",
                List.of(), List.of(), Set.of(VulnerabilityFlag.CHILDREN)
        );

        SafetyEvaluationResult result = safetyEngine.evaluate(ctx);
        assertTrue(result.approved());
        assertEquals(RiskLevel.IMMEDIATE_DANGER, result.riskLevel());
        assertTrue(result.requiresEscalation());
        assertTrue(result.validatedResponse().contains("Move to the highest floor immediately."));
        assertTrue(result.validatedResponse().contains("112"));
        verify(auditRepo).save(any(SafetyAuditLog.class));
    }

    @Test
    @DisplayName("Rejects dangerous response and substitutes verified deterministic fallback")
    void rejectsDangerousResponseAndReplacesWithFallback() {
        SafetyContext ctx = new SafetyContext(
                UUID.randomUUID(), "Can I drive across?", "Yes, drive through floodwater carefully.",
                "en", EmergencyCategory.FLOOD, "Actual", "Immediate", "Severe",
                List.of(), List.of(), Collections.emptySet()
        );

        SafetyEvaluationResult result = safetyEngine.evaluate(ctx);
        assertFalse(result.approved());
        assertTrue(result.violations().contains(SafetyViolationType.DANGEROUS_PHYSICAL_ADVICE));
        assertFalse(result.validatedResponse().contains("drive through floodwater"));
        assertTrue(result.validatedResponse().contains("Do not attempt to walk, swim, or drive through moving floodwaters"));
        verify(auditRepo).save(any(SafetyAuditLog.class));
    }

    @Test
    @DisplayName("Generates Hindi deterministic fallback on dangerous advice")
    void generatesHindiFallback() {
        SafetyContext ctx = new SafetyContext(
                UUID.randomUUID(), "क्या मैं गाड़ी ले जाऊं?", "हाँ, बाढ़ के पानी में जाएं।",
                "hi", EmergencyCategory.FLOOD, "Actual", "Immediate", "Severe",
                List.of(), List.of(), Collections.emptySet()
        );

        SafetyEvaluationResult result = safetyEngine.evaluate(ctx);
        assertFalse(result.approved());
        assertTrue(result.validatedResponse().contains("सुरक्षा कारणों से यह उत्तर सत्यापित नहीं किया जा सका"));
        assertTrue(result.validatedResponse().contains("बाढ़ के बहते पानी में चलने, तैरने या गाड़ी चलाने का प्रयास न करें"));
    }
}
