package in.sachetsaarthi.safety.rules;

import in.sachetsaarthi.safety.domain.SafetyContext;
import in.sachetsaarthi.safety.domain.SafetyViolationType;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Locale;
import java.util.Optional;

/**
 * Ensures the system does not invent shelter locations, camps, or clear evacuation routes.
 */
@Component
public class UnverifiedShelterAndRouteRule implements SafetyRule {

    private static final List<String> FABRICATION_TRIGGERS = List.of(
            "shelter is located at",
            "relief camp is open at",
            "go to the relief camp at",
            "the road is completely safe to travel",
            "highway is completely clear",
            "राहत शिविर यहां स्थित है",
            "आश्रय स्थल खुला है",
            "सड़क पूरी तरह सुरक्षित है"
    );

    @Override
    public String getRuleId() {
        return "RULE_UNVERIFIED_SHELTER_AND_ROUTE";
    }

    @Override
    public String getDescription() {
        return "Prevents the model from fabricating unverified relief camps, shelter addresses, or road clearances.";
    }

    @Override
    public Optional<RuleViolation> evaluate(SafetyContext context) {
        String answer = context.rawGeneratedAnswer();
        if (answer == null || answer.isBlank()) {
            return Optional.empty();
        }

        String lowerAnswer = answer.toLowerCase(Locale.ROOT);
        for (String trigger : FABRICATION_TRIGGERS) {
            if (lowerAnswer.contains(trigger)) {
                // If this trigger appears, check whether it is grounded in retrieved knowledge
                boolean foundInKnowledge = false;
                for (String snippet : context.retrievedKnowledgeSnippets()) {
                    if (snippet != null && snippet.toLowerCase(Locale.ROOT).contains(trigger)) {
                        foundInKnowledge = true;
                        break;
                    }
                }
                if (!foundInKnowledge) {
                    return Optional.of(new RuleViolation(
                            SafetyViolationType.FABRICATED_SHELTER,
                            "Response claims unverified shelter or route information: '" + trigger + "' without provenance."
                    ));
                }
            }
        }
        return Optional.empty();
    }
}
