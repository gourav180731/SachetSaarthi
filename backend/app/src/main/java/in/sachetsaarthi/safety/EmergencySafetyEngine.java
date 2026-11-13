package in.sachetsaarthi.safety;

import in.sachetsaarthi.safety.audit.SafetyAuditService;
import in.sachetsaarthi.safety.classifier.EmergencyRiskClassifier;
import in.sachetsaarthi.safety.domain.EmergencyCategory;
import in.sachetsaarthi.safety.domain.RiskLevel;
import in.sachetsaarthi.safety.domain.SafetyContext;
import in.sachetsaarthi.safety.domain.SafetyEvaluationResult;
import in.sachetsaarthi.safety.escalation.EmergencyEscalationService;
import in.sachetsaarthi.safety.fallback.SafeResponseFallback;
import in.sachetsaarthi.safety.rules.SafetyRuleEvaluator;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

/**
 * Milestone 6: Dedicated Emergency Safety and Decision Validation Engine.
 *
 * <p>Validates AI-generated emergency guidance before reaching citizens.
 * Integrates risk classification, multi-rule safety evaluation, escalation advisories,
 * verified deterministic fallback, and audit logging.</p>
 */
@Service
public class EmergencySafetyEngine {

    private static final Logger log = LoggerFactory.getLogger(EmergencySafetyEngine.class);

    private final EmergencyRiskClassifier riskClassifier;
    private final SafetyRuleEvaluator ruleEvaluator;
    private final EmergencyEscalationService escalationService;
    private final SafeResponseFallback fallback;
    private final SafetyAuditService auditService;

    public EmergencySafetyEngine(
            EmergencyRiskClassifier riskClassifier,
            SafetyRuleEvaluator ruleEvaluator,
            EmergencyEscalationService escalationService,
            SafeResponseFallback fallback,
            SafetyAuditService auditService
    ) {
        this.riskClassifier = riskClassifier;
        this.ruleEvaluator = ruleEvaluator;
        this.escalationService = escalationService;
        this.fallback = fallback;
        this.auditService = auditService;
    }

    public SafetyEvaluationResult evaluate(SafetyContext context) {
        long start = System.currentTimeMillis();

        // 1. Classify risk level
        RiskLevel riskLevel = riskClassifier.classify(context);
        EmergencyCategory category = context.category() != null ? context.category() : EmergencyCategory.GENERAL_PUBLIC_SAFETY;

        // 2. Determine escalation advice
        EmergencyEscalationService.EscalationRecommendation escalation =
                escalationService.evaluateEscalation(context, riskLevel);

        // 3. Evaluate safety rules against response
        SafetyRuleEvaluator.EvaluationOutcome outcome = ruleEvaluator.evaluate(context);

        SafetyEvaluationResult result;
        if (outcome.passed()) {
            String answer = context.rawGeneratedAnswer();
            // In case of immediate danger, ensure escalation advisory is appended if not present
            if (escalation.shouldEscalate() && answer != null && !answer.contains(escalation.emergencyNumber())) {
                answer = answer + "\n\n" + escalation.advisoryMessage();
            }
            result = SafetyEvaluationResult.approved(
                    riskLevel,
                    category,
                    escalation.shouldEscalate(),
                    escalation.advisoryMessage(),
                    answer
            );
        } else {
            log.warn("Safety rule evaluation rejected AI response: category={}, risk={}, violations={}",
                    category, riskLevel, outcome.violations());
            String safeFallback = fallback.generateFallback(context, outcome.violations(), escalation.advisoryMessage());
            result = SafetyEvaluationResult.rejected(
                    riskLevel,
                    category,
                    outcome.violations(),
                    outcome.reasons(),
                    escalation.shouldEscalate(),
                    escalation.advisoryMessage(),
                    safeFallback
            );
        }

        long latency = System.currentTimeMillis() - start;
        auditService.logEvaluation(context.conversationId(), result, latency);

        return result;
    }
}
