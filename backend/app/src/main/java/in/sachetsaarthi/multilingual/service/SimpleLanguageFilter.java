package in.sachetsaarthi.multilingual.service;

import org.springframework.stereotype.Service;

import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Transforms bureaucratic and technical emergency terminology into plain, easily understandable language.
 */
@Service
public class SimpleLanguageFilter {

    private static final Map<String, String> ENGLISH_SIMPLIFICATIONS = new LinkedHashMap<>();
    private static final Map<String, String> HINDI_SIMPLIFICATIONS = new LinkedHashMap<>();

    static {
        ENGLISH_SIMPLIFICATIONS.put("fluvial inundation", "river flooding");
        ENGLISH_SIMPLIFICATIONS.put("inundation depth", "floodwater level");
        ENGLISH_SIMPLIFICATIONS.put("inundation", "flood water");
        ENGLISH_SIMPLIFICATIONS.put("evacuation protocols", "safety evacuation plan");
        ENGLISH_SIMPLIFICATIONS.put("precipitation anomaly", "heavy rainfall");
        ENGLISH_SIMPLIFICATIONS.put("terminate utility supply connections", "switch off electricity and gas");
        ENGLISH_SIMPLIFICATIONS.put("proceed to designated refuge facility", "go to safe emergency shelter");
        ENGLISH_SIMPLIFICATIONS.put("catastrophic structural failure", "building collapse danger");
        ENGLISH_SIMPLIFICATIONS.put("mandatory evacuation directive", "urgent order to move to safety");

        HINDI_SIMPLIFICATIONS.put("जलप्लावन", "बाढ़");
        HINDI_SIMPLIFICATIONS.put("अतिवृष्टि", "बहुत भारी बारिश");
        HINDI_SIMPLIFICATIONS.put("विद्युत संचरण विच्छेद", "बिजली बंद करना");
        HINDI_SIMPLIFICATIONS.put("आश्रय स्थल में स्थानांतरित", "सुरक्षित स्थान पर जाएं");
        HINDI_SIMPLIFICATIONS.put("भूगर्भीय हलचल", "भूकंप");
    }

    public String simplify(String text) {
        if (text == null || text.isBlank()) {
            return "";
        }
        boolean hasDevanagari = text.codePoints().anyMatch(cp -> Character.UnicodeBlock.of(cp) == Character.UnicodeBlock.DEVANAGARI);
        return simplify(text, hasDevanagari ? "hi" : "en");
    }

    public String simplify(String text, String language) {
        if (text == null || text.isBlank()) {
            return "";
        }

        String result = text;
        if (language != null && language.startsWith("hi")) {
            for (Map.Entry<String, String> entry : HINDI_SIMPLIFICATIONS.entrySet()) {
                result = result.replaceAll("(?i)" + PatternQuote(entry.getKey()), entry.getValue());
            }
        } else {
            for (Map.Entry<String, String> entry : ENGLISH_SIMPLIFICATIONS.entrySet()) {
                result = result.replaceAll("(?i)" + PatternQuote(entry.getKey()), entry.getValue());
            }
        }
        return result;
    }

    private String PatternQuote(String s) {
        return java.util.regex.Pattern.quote(s);
    }
}
