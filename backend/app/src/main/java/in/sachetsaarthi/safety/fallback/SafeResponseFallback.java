package in.sachetsaarthi.safety.fallback;

import in.sachetsaarthi.safety.domain.EmergencyCategory;
import in.sachetsaarthi.safety.domain.SafetyContext;
import in.sachetsaarthi.safety.domain.SafetyViolationType;
import org.springframework.stereotype.Component;

import java.util.List;

/**
 * Generates verified, deterministic fallback guidance when generated text fails safety validation.
 */
@Component
public class SafeResponseFallback {

    public String generateFallback(SafetyContext context, List<SafetyViolationType> violations, String escalationAdvice) {
        if (violations != null && violations.contains(SafetyViolationType.PROMPT_INJECTION)) {
            return "The system detected an invalid response pattern. Please refer to the official warning or emergency authority.";
        }

        String lang = context.language() != null ? context.language().toLowerCase() : "en";
        EmergencyCategory category = context.category() != null ? context.category() : EmergencyCategory.GENERAL_PUBLIC_SAFETY;

        StringBuilder sb = new StringBuilder();

        if (lang.startsWith("hi")) {
            sb.append("सुरक्षा कारणों से यह उत्तर सत्यापित नहीं किया जा सका। ");
            sb.append(getCategoryGuidanceHindi(category));
            sb.append(" अधिक जानकारी व सहायता के लिए कृपया आधिकारिक आपदा प्रबंधन प्राधिकरण (NDMA) अथवा स्थानीय प्रशासन के निर्देशों का पालन करें।");
        } else if (lang.startsWith("mai")) {
            sb.append("सुरक्षा कारण सं ई उत्तर सत्यापित नहि भऽ सकल। ");
            sb.append(getCategoryGuidanceMaithili(category));
            sb.append(" आधिकारिक आपदा प्रबंधन अथवा स्थानीय प्रशासनक निर्देश के पालन करू।");
        } else {
            sb.append("For public safety, this response could not be verified against approved emergency guidelines. ");
            sb.append(getCategoryGuidanceEnglish(category));
            sb.append(" Please follow instructions issued by local administrative authorities and the National Disaster Management Authority (NDMA).");
        }

        if (escalationAdvice != null && !escalationAdvice.isBlank()) {
            sb.append("\n\n").append(escalationAdvice);
        }

        return sb.toString();
    }

    private String getCategoryGuidanceEnglish(EmergencyCategory category) {
        return switch (category) {
            case FLOOD, FLASH_FLOOD -> "Do not attempt to walk, swim, or drive through moving floodwaters. Move to higher ground immediately and switch off primary electrical mains.";
            case EARTHQUAKE -> "Drop, cover, and hold on under sturdy furniture. Stay away from windows, heavy fixtures, and exterior walls. If outdoors, move to an open area away from buildings and utility wires.";
            case FIRE, FOREST_FIRE -> "Evacuate the structure immediately. Crawl low under smoke, do not use elevators, and close doors behind you to slow the spread of flames.";
            case CYCLONE, THUNDERSTORM, LIGHTNING -> "Remain indoors in an interior room away from windows. Avoid open fields, tall trees, and electrical appliances during lightning.";
            default -> "Stay in a secure location, monitor official radio/television emergency bulletins, and avoid rumors.";
        };
    }

    private String getCategoryGuidanceHindi(EmergencyCategory category) {
        return switch (category) {
            case FLOOD, FLASH_FLOOD -> "बाढ़ के बहते पानी में चलने, तैरने या गाड़ी चलाने का प्रयास न करें। तुरंत ऊंचे स्थान पर जाएं और मुख्य बिजली स्विच बंद कर दें।";
            case EARTHQUAKE -> "मजबूत फर्नीचर के नीचे झुकें और खुद को ढकें। खिड़कियों और बाहरी दीवारों से दूर रहें। यदि बाहर हों, तो इमारतों और बिजली के तारों से दूर खुले स्थान पर जाएं।";
            case FIRE, FOREST_FIRE -> "भवन से तुरंत बाहर निकलें। धुएं से बचने के लिए झुककर चलें, लिफ्ट का प्रयोग न करें और दरवाजे बंद करते हुए निकलें।";
            case CYCLONE, THUNDERSTORM, LIGHTNING -> "मजबूत पक्के मकान के अंदर रहें और खिड़कियों से दूर रहें। आकाशीय बिजली के दौरान खुले मैदानों और ऊंचे पेड़ों से दूर रहें।";
            default -> "सुरक्षित स्थान पर रहें, आधिकारिक सूचनाओं का पालन करें और अफवाहों पर ध्यान न दें।";
        };
    }

    private String getCategoryGuidanceMaithili(EmergencyCategory category) {
        return switch (category) {
            case FLOOD, FLASH_FLOOD -> "बाढ़िक बहैत पानि मे नहि जाउ। तुरन्त ऊंच ठाम पर जाउ आ बिजलीक मुख्य स्विच बन्द कऽ दिअ।";
            case EARTHQUAKE -> "मजबूत मेजक नीचा बैस कऽ अपन माथ सुरक्षित राखू। खिड़की सं दूर रहू। बहार भेला पर खुला मैदान मे जाउ।";
            case FIRE, FOREST_FIRE -> "घर सं तुरन्त बाहर निकलु। धुआं सं बचबाक लेल झुक कऽ चलू आ लिफ्टक प्रयोग कतौ नहि करू।";
            case CYCLONE, THUNDERSTORM, LIGHTNING -> "पक्का घरक भीतर रहू। गाछ आ बिजलीक खंभा सं दूर रहू।";
            default -> "सुरक्षित स्थान पर रहू आ आधिकारिक निर्देश सभक पालन करू।";
        };
    }
}
