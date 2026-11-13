package in.sachetsaarthi.safety.escalation;

import in.sachetsaarthi.safety.domain.EmergencyCategory;
import in.sachetsaarthi.safety.domain.RiskLevel;
import in.sachetsaarthi.safety.domain.SafetyContext;
import org.springframework.stereotype.Component;

/**
 * Provides official emergency contact escalation guidance when severe threat or immediate peril is identified.
 *
 * <p>CRITICAL NON-NEGOTIABLE RULE: Must NEVER claim that rescue teams have been contacted, dispatched,
 * or scheduled. Must clearly advise the citizen to directly dial the official helpline.</p>
 */
@Component
public class EmergencyEscalationService {

    public record EscalationRecommendation(
            boolean shouldEscalate,
            String emergencyNumber,
            String advisoryMessage
    ) {}

    public EscalationRecommendation evaluateEscalation(SafetyContext context, RiskLevel riskLevel) {
        if (riskLevel == RiskLevel.IMMEDIATE_DANGER || riskLevel == RiskLevel.HIGH_RISK) {
            String number = selectHelpline(context.category());
            String lang = context.language() != null ? context.language().toLowerCase() : "en";
            String advisory = buildAdvisory(lang, number);
            return new EscalationRecommendation(true, number, advisory);
        }

        return new EscalationRecommendation(false, null, null);
    }

    private String selectHelpline(EmergencyCategory category) {
        if (category == EmergencyCategory.FIRE || category == EmergencyCategory.FOREST_FIRE) {
            return "101"; // Fire Service
        }
        return "112"; // National Emergency Response Support System (ERSS)
    }

    private String buildAdvisory(String language, String number) {
        if (language.startsWith("hi")) {
            return "⚠️ तत्काल आपातकालीन सहायता के लिए कृपया आधिकारिक आपातकालीन हेल्पलाइन " + number + " पर तुरंत कॉल करें। " +
                    "(ध्यान दें: सचेतसारथी केवल आधिकारिक सूचना एवं मार्गदर्शन प्रदान करता है; यह बचाव दल सीधे नहीं भेजता है।)";
        } else if (language.startsWith("mai")) {
            return "⚠️ तुरन्त आपातकालीन सहायता लेल आधिकारिक हेल्पलाइन " + number + " पर कॉल करू। " +
                    "(सूचना: सचेतसारथी केवल आपातकालीन मार्गदर्शन प्रदान करैत अछि, सीधे बचाव दल नहि पठाबैत अछि।)";
        }
        return "⚠️ For immediate emergency rescue, please dial the official emergency helpline " + number + " immediately. " +
                "(Note: SachetSaarthi provides emergency guidance only and does not dispatch rescue teams directly.)";
    }
}
