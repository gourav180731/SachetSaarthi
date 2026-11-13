package in.sachetsaarthi.ai.intent;

import in.sachetsaarthi.ai.language.Language;
import org.springframework.stereotype.Component;

import java.util.LinkedHashMap;
import java.util.Locale;
import java.util.Map;

/**
 * Extensible, deterministic emergency intent classifier supporting English, Hindi, and Maithili.
 */
@Component
public class IntentClassifier {

    private static final Map<String, Intent> PHRASES = new LinkedHashMap<>();

    static {
        // 1. High priority: Vulnerable populations & assistance
        PHRASES.put("children", Intent.CHILD_SAFETY);
        PHRASES.put("child", Intent.CHILD_SAFETY);
        PHRASES.put("baby", Intent.CHILD_SAFETY);
        PHRASES.put("बच्चे", Intent.CHILD_SAFETY);
        PHRASES.put("बच्चों", Intent.CHILD_SAFETY);
        PHRASES.put("बच्चा", Intent.CHILD_SAFETY);
        PHRASES.put("शिशु", Intent.CHILD_SAFETY);
        PHRASES.put("बालक", Intent.CHILD_SAFETY);

        PHRASES.put("elderly", Intent.ELDERLY_SAFETY);
        PHRASES.put("old people", Intent.ELDERLY_SAFETY);
        PHRASES.put("senior", Intent.ELDERLY_SAFETY);
        PHRASES.put("बुजुर्ग", Intent.ELDERLY_SAFETY);
        PHRASES.put("बुजुर्गों", Intent.ELDERLY_SAFETY);
        PHRASES.put("वृद्ध", Intent.ELDERLY_SAFETY);
        PHRASES.put("वृद्धों", Intent.ELDERLY_SAFETY);
        PHRASES.put("बूढ़े", Intent.ELDERLY_SAFETY);

        PHRASES.put("accessibility", Intent.ACCESSIBILITY_ASSISTANCE);
        PHRASES.put("disabled", Intent.ACCESSIBILITY_ASSISTANCE);
        PHRASES.put("wheelchair", Intent.ACCESSIBILITY_ASSISTANCE);
        PHRASES.put("दिव्यांग", Intent.ACCESSIBILITY_ASSISTANCE);
        PHRASES.put("दिव्यांगों", Intent.ACCESSIBILITY_ASSISTANCE);
        PHRASES.put("विकलांग", Intent.ACCESSIBILITY_ASSISTANCE);

        PHRASES.put("helpline", Intent.EMERGENCY_CONTACT_INFORMATION);
        PHRASES.put("emergency contact", Intent.EMERGENCY_CONTACT_INFORMATION);
        PHRASES.put("contact number", Intent.EMERGENCY_CONTACT_INFORMATION);
        PHRASES.put("phone number", Intent.EMERGENCY_CONTACT_INFORMATION);
        PHRASES.put("हेल्पलाइन", Intent.EMERGENCY_CONTACT_INFORMATION);
        PHRASES.put("संपर्क", Intent.EMERGENCY_CONTACT_INFORMATION);
        PHRASES.put("आपातकालीन नंबर", Intent.EMERGENCY_CONTACT_INFORMATION);

        PHRASES.put("medical", Intent.MEDICAL_EMERGENCY_GUIDANCE);
        PHRASES.put("doctor", Intent.MEDICAL_EMERGENCY_GUIDANCE);
        PHRASES.put("injured", Intent.MEDICAL_EMERGENCY_GUIDANCE);
        PHRASES.put("medicine", Intent.MEDICAL_EMERGENCY_GUIDANCE);
        PHRASES.put("चिकित्सा", Intent.MEDICAL_EMERGENCY_GUIDANCE);
        PHRASES.put("दवा", Intent.MEDICAL_EMERGENCY_GUIDANCE);
        PHRASES.put("इलाज", Intent.MEDICAL_EMERGENCY_GUIDANCE);
        PHRASES.put("घायल", Intent.MEDICAL_EMERGENCY_GUIDANCE);

        // 2. Specific disaster categories (Hindi, Maithili, English)
        PHRASES.put("flood", Intent.FLOOD_GUIDANCE);
        PHRASES.put("बाढ़", Intent.FLOOD_GUIDANCE);
        PHRASES.put("जलभराव", Intent.FLOOD_GUIDANCE);
        PHRASES.put("पानी घुस", Intent.FLOOD_GUIDANCE);
        PHRASES.put("पानी आबि गेल", Intent.FLOOD_GUIDANCE);
        PHRASES.put("डूबा", Intent.FLOOD_GUIDANCE);

        PHRASES.put("landslide", Intent.LANDSLIDE_GUIDANCE);
        PHRASES.put("भूस्खलन", Intent.LANDSLIDE_GUIDANCE);
        PHRASES.put("मलबा", Intent.LANDSLIDE_GUIDANCE);
        PHRASES.put("पहाड़ गिरना", Intent.LANDSLIDE_GUIDANCE);
        PHRASES.put("पहिर", Intent.LANDSLIDE_GUIDANCE);

        PHRASES.put("earthquake", Intent.EARTHQUAKE_GUIDANCE);
        PHRASES.put("भूकंप", Intent.EARTHQUAKE_GUIDANCE);
        PHRASES.put("भूडोल", Intent.EARTHQUAKE_GUIDANCE);
        PHRASES.put("कंपन", Intent.EARTHQUAKE_GUIDANCE);

        PHRASES.put("fire", Intent.FIRE_GUIDANCE);
        PHRASES.put("आग", Intent.FIRE_GUIDANCE);
        PHRASES.put("अग्नि", Intent.FIRE_GUIDANCE);
        PHRASES.put("अग्निकांड", Intent.FIRE_GUIDANCE);

        PHRASES.put("cyclone", Intent.CYCLONE_GUIDANCE);
        PHRASES.put("चक्रवात", Intent.CYCLONE_GUIDANCE);
        PHRASES.put("तूफान", Intent.CYCLONE_GUIDANCE);
        PHRASES.put("आंधी", Intent.CYCLONE_GUIDANCE);
        PHRASES.put("बवंडर", Intent.CYCLONE_GUIDANCE);

        PHRASES.put("weather", Intent.WEATHER_WARNING);
        PHRASES.put("मौसम", Intent.WEATHER_WARNING);
        PHRASES.put("बारिश", Intent.WEATHER_WARNING);
        PHRASES.put("वर्षा", Intent.WEATHER_WARNING);

        // 3. Action guidance: Avoidance / Evacuation
        PHRASES.put("what should i avoid", Intent.WHAT_TO_AVOID);
        PHRASES.put("what to avoid", Intent.WHAT_TO_AVOID);
        PHRASES.put("avoid", Intent.WHAT_TO_AVOID);
        PHRASES.put("क्या न करें", Intent.WHAT_TO_AVOID);
        PHRASES.put("क्या नहीं करना", Intent.WHAT_TO_AVOID);
        PHRASES.put("किससे बचें", Intent.WHAT_TO_AVOID);
        PHRASES.put("बचें", Intent.WHAT_TO_AVOID);
        PHRASES.put("की नहि करी", Intent.WHAT_TO_AVOID);
        PHRASES.put("की नहि करू", Intent.WHAT_TO_AVOID);

        PHRASES.put("evacuate", Intent.EVACUATION_GUIDANCE);
        PHRASES.put("evacuation", Intent.EVACUATION_GUIDANCE);
        PHRASES.put("shelter", Intent.EVACUATION_GUIDANCE);
        PHRASES.put("निकासी", Intent.EVACUATION_GUIDANCE);
        PHRASES.put("सुरक्षित स्थान", Intent.EVACUATION_GUIDANCE);
        PHRASES.put("ऊंचे स्थान", Intent.EVACUATION_GUIDANCE);

        // 4. Action guidance: What happened / What to do
        PHRASES.put("what happened", Intent.WHAT_HAPPENED);
        PHRASES.put("what is happening", Intent.WHAT_HAPPENED);
        PHRASES.put("क्या हुआ", Intent.WHAT_HAPPENED);
        PHRASES.put("क्या हो रहा है", Intent.WHAT_HAPPENED);
        PHRASES.put("की भेल", Intent.WHAT_HAPPENED);
        PHRASES.put("की भ' रहल अछि", Intent.WHAT_HAPPENED);

        PHRASES.put("what should i do", Intent.WHAT_TO_DO);
        PHRASES.put("what to do", Intent.WHAT_TO_DO);
        PHRASES.put("what can i do", Intent.WHAT_TO_DO);
        PHRASES.put("how to protect", Intent.WHAT_TO_DO);
        PHRASES.put("क्या करें", Intent.WHAT_TO_DO);
        PHRASES.put("क्या करना चाहिए", Intent.WHAT_TO_DO);
        PHRASES.put("की करी", Intent.WHAT_TO_DO);
        PHRASES.put("की करू", Intent.WHAT_TO_DO);
        PHRASES.put("की करबाक चाही", Intent.WHAT_TO_DO);
    }

    public Intent classify(String question, Language language) {
        if (question == null || question.isBlank()) return Intent.UNKNOWN;
        String lower = question.toLowerCase(Locale.ROOT);

        // Check phrases in priority order
        for (Map.Entry<String, Intent> entry : PHRASES.entrySet()) {
            if (lower.contains(entry.getKey())) {
                return entry.getValue();
            }
        }

        return Intent.GENERAL_EMERGENCY_INFORMATION;
    }
}
