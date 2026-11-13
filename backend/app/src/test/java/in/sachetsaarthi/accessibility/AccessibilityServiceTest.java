package in.sachetsaarthi.accessibility;

import in.sachetsaarthi.accessibility.domain.AccessibilityEvaluationResult;
import in.sachetsaarthi.accessibility.domain.WcagStandard;
import in.sachetsaarthi.accessibility.service.AccessibilityService;
import in.sachetsaarthi.multilingual.service.SimpleLanguageFilter;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

class AccessibilityServiceTest {

    private AccessibilityService accessibilityService;

    @BeforeEach
    void setUp() {
        accessibilityService = new AccessibilityService(new SimpleLanguageFilter());
    }

    @Test
    @DisplayName("Simple clear emergency advice scores high readability and is WCAG compliant")
    void testClearAdviceScoresHigh() {
        String advice = "Turn off the power switch. Move to high ground immediately. Call 112 for help.";
        AccessibilityEvaluationResult result = accessibilityService.evaluateText(advice);

        assertThat(result.screenReaderSafe()).isTrue();
        assertThat(result.issuesFound()).isEmpty();
        assertThat(result.simplifiedText()).isNotEmpty();
    }

    @Test
    @DisplayName("Advice containing raw URL flags screen reader issue")
    void testRawUrlFlaggedForScreenReader() {
        String advice = "For shelter updates visit https://disaster.gov.in/shelters/list immediately.";
        AccessibilityEvaluationResult result = accessibilityService.evaluateText(advice);

        assertThat(result.screenReaderSafe()).isFalse();
        assertThat(result.issuesFound()).anyMatch(i -> i.contains("URLs"));
    }

    @Test
    @DisplayName("Advice containing sensory/directional instructions flags WCAG 1.3.3 issue")
    void testDirectionalInstructionsFlagged() {
        String advice = "To find the evacuation route, click the red button on the right.";
        AccessibilityEvaluationResult result = accessibilityService.evaluateText(advice);

        assertThat(result.screenReaderSafe()).isFalse();
        assertThat(result.issuesFound()).anyMatch(i -> i.contains("visual-only"));
    }

    @Test
    @DisplayName("Bureaucratic jargon is simplified using SimpleLanguageFilter")
    void testJargonIsSimplified() {
        String complexText = "Initiate evacuation protocols due to high inundation and meteorological precipitation.";
        AccessibilityEvaluationResult result = accessibilityService.evaluateText(complexText);

        assertThat(result.simplifiedText()).doesNotContain("inundation");
        assertThat(result.simplifiedText()).contains("flood water");
    }

    @Test
    @DisplayName("Returns comprehensive WCAG 2.1 AA checklist")
    void testWcagStandardsChecklist() {
        List<WcagStandard> standards = accessibilityService.getWcagComplianceStandards();

        assertThat(standards).isNotEmpty();
        assertThat(standards).allMatch(s -> s.status().equals("PASSED"));
        assertThat(standards).anyMatch(s -> s.criterion().contains("Focus Visible"));
        assertThat(standards).anyMatch(s -> s.criterion().contains("Bypass Blocks"));
    }
}
