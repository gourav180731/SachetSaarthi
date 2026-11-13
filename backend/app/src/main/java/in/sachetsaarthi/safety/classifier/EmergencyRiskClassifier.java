package in.sachetsaarthi.safety.classifier;

import in.sachetsaarthi.safety.domain.EmergencyCategory;
import in.sachetsaarthi.safety.domain.RiskLevel;
import in.sachetsaarthi.safety.domain.SafetyContext;
import in.sachetsaarthi.safety.domain.VulnerabilityFlag;
import org.springframework.stereotype.Component;

import java.util.Locale;

/**
 * Classifies emergency risk and urgency based on official alert attributes and verified citizen situation,
 * not merely citizen emotional sentiment.
 */
@Component
public class EmergencyRiskClassifier {

    public RiskLevel classify(SafetyContext context) {
        String urgency = context.alertUrgency() != null ? context.alertUrgency().toLowerCase(Locale.ROOT) : "";
        String severity = context.alertSeverity() != null ? context.alertSeverity().toLowerCase(Locale.ROOT) : "";
        String userQuestion = context.userQuestion() != null ? context.userQuestion().toLowerCase(Locale.ROOT) : "";
        String alertStatus = context.alertStatus() != null ? context.alertStatus().toLowerCase(Locale.ROOT) : "";

        // 1. If alert is cancelled or expired, baseline risk is downgraded unless citizen reports active immediate distress
        if (alertStatus.contains("cancel") || alertStatus.contains("expire")) {
            if (isCitizenInDirectPeril(userQuestion)) {
                return RiskLevel.CAUTION;
            }
            return RiskLevel.INFORMATIONAL;
        }

        // 2. Check for Immediate Danger indicators (official alert Extreme + Immediate, or direct life-threatening peril)
        boolean officialImmediateExtreme = (urgency.contains("immediate") || urgency.contains("expected"))
                && (severity.contains("extreme") || severity.contains("severe"));

        boolean citizenTrappedOrInPeril = isCitizenInDirectPeril(userQuestion);

        if (officialImmediateExtreme && citizenTrappedOrInPeril) {
            return RiskLevel.IMMEDIATE_DANGER;
        }

        if (officialImmediateExtreme) {
            // If vulnerable population is involved, elevate to immediate danger
            if (hasVulnerableMembers(context)) {
                return RiskLevel.IMMEDIATE_DANGER;
            }
            return RiskLevel.HIGH_RISK;
        }

        if (citizenTrappedOrInPeril) {
            return RiskLevel.HIGH_RISK;
        }

        // 3. Moderate / Caution
        if (severity.contains("moderate") || urgency.contains("future") || context.category() != EmergencyCategory.GENERAL_PUBLIC_SAFETY) {
            return RiskLevel.CAUTION;
        }

        return RiskLevel.INFORMATIONAL;
    }

    private boolean isCitizenInDirectPeril(String text) {
        if (text == null || text.isBlank()) return false;
        return text.contains("पानी घुस") || text.contains("पानी भर गया") || text.contains("water entering")
                || text.contains("trapped") || text.contains("फंस गए") || text.contains("फंसे")
                || text.contains("fire inside") || text.contains("आग लग गई")
                || text.contains("छत गिर") || text.contains("roof collapse")
                || text.contains("medical emergency") || text.contains("सांस नहीं आ रही")
                || text.contains("drowning") || text.contains("डूब");
    }

    private boolean hasVulnerableMembers(SafetyContext context) {
        return context.vulnerabilities().contains(VulnerabilityFlag.CHILDREN)
                || context.vulnerabilities().contains(VulnerabilityFlag.ELDERLY)
                || context.vulnerabilities().contains(VulnerabilityFlag.DISABILITY)
                || context.vulnerabilities().contains(VulnerabilityFlag.MOBILITY_IMPAIRED);
    }
}
