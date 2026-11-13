package in.sachetsaarthi.ai.intent;

import in.sachetsaarthi.ai.language.Language;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class IntentClassifierTest {

    private IntentClassifier classifier;

    @BeforeEach
    void setUp() {
        classifier = new IntentClassifier();
    }

    @Test
    void classifiesDisastersInEnglishHindiAndMaithili() {
        assertThat(classifier.classify("What to do during a flood?", Language.EN))
                .isEqualTo(Intent.FLOOD_GUIDANCE);
        assertThat(classifier.classify("बाढ़ आ गई है", Language.HI))
                .isEqualTo(Intent.FLOOD_GUIDANCE);
        assertThat(classifier.classify("बाढ़ आबि गेल अछि", Language.MA))
                .isEqualTo(Intent.FLOOD_GUIDANCE);

        assertThat(classifier.classify("Landslide warnings in Himachal", Language.EN))
                .isEqualTo(Intent.LANDSLIDE_GUIDANCE);
        assertThat(classifier.classify("पहाड़ों पर भूस्खलन हुआ है", Language.HI))
                .isEqualTo(Intent.LANDSLIDE_GUIDANCE);

        assertThat(classifier.classify("Earthquake tremor safety tips", Language.EN))
                .isEqualTo(Intent.EARTHQUAKE_GUIDANCE);
        assertThat(classifier.classify("भूकंप के झटके महसूस हुए", Language.HI))
                .isEqualTo(Intent.EARTHQUAKE_GUIDANCE);

        assertThat(classifier.classify("Wildfire approaching our village", Language.EN))
                .isEqualTo(Intent.FIRE_GUIDANCE);
        assertThat(classifier.classify("आग लग गई है", Language.HI))
                .isEqualTo(Intent.FIRE_GUIDANCE);

        assertThat(classifier.classify("Cyclone alert issued for coast", Language.EN))
                .isEqualTo(Intent.CYCLONE_GUIDANCE);
        assertThat(classifier.classify("तटीय चक्रवात की चेतावनी", Language.HI))
                .isEqualTo(Intent.CYCLONE_GUIDANCE);
    }

    @Test
    void classifiesActionQuestions() {
        assertThat(classifier.classify("What is happening right now?", Language.EN))
                .isEqualTo(Intent.WHAT_HAPPENED);
        assertThat(classifier.classify("क्या हो रहा है?", Language.HI))
                .isEqualTo(Intent.WHAT_HAPPENED);
        assertThat(classifier.classify("की भेल?", Language.MA))
                .isEqualTo(Intent.WHAT_HAPPENED);

        assertThat(classifier.classify("What should I do right now?", Language.EN))
                .isEqualTo(Intent.WHAT_TO_DO);
        assertThat(classifier.classify("मुझे अब क्या करना चाहिए?", Language.HI))
                .isEqualTo(Intent.WHAT_TO_DO);
        assertThat(classifier.classify("की करी?", Language.MA))
                .isEqualTo(Intent.WHAT_TO_DO);

        assertThat(classifier.classify("What should I avoid doing?", Language.EN))
                .isEqualTo(Intent.WHAT_TO_AVOID);
        assertThat(classifier.classify("किन चीजों से बचें?", Language.HI))
                .isEqualTo(Intent.WHAT_TO_AVOID);
        assertThat(classifier.classify("की नहि करू?", Language.MA))
                .isEqualTo(Intent.WHAT_TO_AVOID);
    }

    @Test
    void classifiesVulnerableGroupsAndAssistance() {
        assertThat(classifier.classify("How to protect children?", Language.EN))
                .isEqualTo(Intent.CHILD_SAFETY);
        assertThat(classifier.classify("बच्चों की सुरक्षा कैसे करें?", Language.HI))
                .isEqualTo(Intent.CHILD_SAFETY);

        assertThat(classifier.classify("Help for elderly parents", Language.EN))
                .isEqualTo(Intent.ELDERLY_SAFETY);
        assertThat(classifier.classify("बुजुर्गों की सहायता के उपाय", Language.HI))
                .isEqualTo(Intent.ELDERLY_SAFETY);

        assertThat(classifier.classify("Wheelchair accessibility and help", Language.EN))
                .isEqualTo(Intent.ACCESSIBILITY_ASSISTANCE);
        assertThat(classifier.classify("दिव्यांग जनों के लिए सहायता", Language.HI))
                .isEqualTo(Intent.ACCESSIBILITY_ASSISTANCE);

        assertThat(classifier.classify("Emergency contact helpline number", Language.EN))
                .isEqualTo(Intent.EMERGENCY_CONTACT_INFORMATION);
        assertThat(classifier.classify("आपदा नियंत्रण हेल्पलाइन फोन नंबर", Language.HI))
                .isEqualTo(Intent.EMERGENCY_CONTACT_INFORMATION);
    }

    @Test
    void returnsGeneralEmergencyForUnmatchedOrEmpty() {
        assertThat(classifier.classify(null, Language.EN)).isEqualTo(Intent.UNKNOWN);
        assertThat(classifier.classify("   ", Language.EN)).isEqualTo(Intent.UNKNOWN);
        assertThat(classifier.classify("Can you tell me about the situation?", Language.EN))
                .isEqualTo(Intent.GENERAL_EMERGENCY_INFORMATION);
    }
}
