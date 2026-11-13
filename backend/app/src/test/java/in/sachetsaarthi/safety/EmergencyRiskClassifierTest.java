package in.sachetsaarthi.safety;

import in.sachetsaarthi.safety.classifier.EmergencyRiskClassifier;
import in.sachetsaarthi.safety.domain.EmergencyCategory;
import in.sachetsaarthi.safety.domain.RiskLevel;
import in.sachetsaarthi.safety.domain.SafetyContext;
import in.sachetsaarthi.safety.domain.VulnerabilityFlag;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.Collections;
import java.util.List;
import java.util.Set;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;

class EmergencyRiskClassifierTest {

    private EmergencyRiskClassifier classifier;

    @BeforeEach
    void setUp() {
        classifier = new EmergencyRiskClassifier();
    }

    @Test
    @DisplayName("Classifies active extreme alert with water entering house as IMMEDIATE_DANGER")
    void classifiesImmediateDanger() {
        SafetyContext ctx = new SafetyContext(
                UUID.randomUUID(), "पानी घर में घुस गया है, हम क्या करें?", "ऊंचे स्थान पर जाएं।",
                "hi", EmergencyCategory.FLOOD, "Actual", "Immediate", "Extreme",
                List.of(), List.of(), Set.of(VulnerabilityFlag.CHILDREN)
        );
        RiskLevel level = classifier.classify(ctx);
        assertEquals(RiskLevel.IMMEDIATE_DANGER, level);
    }

    @Test
    @DisplayName("Elevates to IMMEDIATE_DANGER when official alert is severe and vulnerable household is involved")
    void elevatesToImmediateDangerForVulnerablePopulation() {
        SafetyContext ctx = new SafetyContext(
                UUID.randomUUID(), "What should we do?", "Stay calm.",
                "en", EmergencyCategory.CYCLONE, "Actual", "Immediate", "Severe",
                List.of(), List.of(), Set.of(VulnerabilityFlag.ELDERLY, VulnerabilityFlag.MOBILITY_IMPAIRED)
        );
        RiskLevel level = classifier.classify(ctx);
        assertEquals(RiskLevel.IMMEDIATE_DANGER, level);
    }

    @Test
    @DisplayName("Classifies general query under moderate alert as CAUTION")
    void classifiesCaution() {
        SafetyContext ctx = new SafetyContext(
                UUID.randomUUID(), "Is it raining outside?", "Light rain expected.",
                "en", EmergencyCategory.THUNDERSTORM, "Actual", "Future", "Moderate",
                List.of(), List.of(), Collections.emptySet()
        );
        RiskLevel level = classifier.classify(ctx);
        assertEquals(RiskLevel.CAUTION, level);
    }

    @Test
    @DisplayName("Downgrades risk level to INFORMATIONAL when alert is cancelled")
    void downgradesOnCancelledAlert() {
        SafetyContext ctx = new SafetyContext(
                UUID.randomUUID(), "Is the flood warning still active?", "No, it was cancelled.",
                "en", EmergencyCategory.FLOOD, "Cancelled", "Immediate", "Severe",
                List.of(), List.of(), Collections.emptySet()
        );
        RiskLevel level = classifier.classify(ctx);
        assertEquals(RiskLevel.INFORMATIONAL, level);
    }
}
