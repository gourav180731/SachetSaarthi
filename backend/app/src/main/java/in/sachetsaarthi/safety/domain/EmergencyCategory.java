package in.sachetsaarthi.safety.domain;

/**
 * Official emergency hazard categories recognized by the Safety & Decision Validation Engine.
 */
public enum EmergencyCategory {
    FLOOD,
    FLASH_FLOOD,
    LANDSLIDE,
    EARTHQUAKE,
    FIRE,
    FOREST_FIRE,
    CYCLONE,
    THUNDERSTORM,
    LIGHTNING,
    HEATWAVE,
    COLD_WAVE,
    BUILDING_COLLAPSE,
    INDUSTRIAL_ACCIDENT,
    CHEMICAL_INCIDENT,
    ROAD_EMERGENCY,
    GENERAL_PUBLIC_SAFETY,
    UNKNOWN_EMERGENCY;

    /**
     * Resolves emergency category from freeform text or hazard string.
     */
    public static EmergencyCategory fromText(String text) {
        if (text == null || text.isBlank()) {
            return UNKNOWN_EMERGENCY;
        }
        String lower = text.toLowerCase();
        if (lower.contains("flash flood") || lower.contains("अचानक बाढ़") || lower.contains("फ़्लैश फ़्लड")) return FLASH_FLOOD;
        if (lower.contains("flood") || lower.contains("बाढ़") || lower.contains("बाढि") || lower.contains("जलभराव")) return FLOOD;
        if (lower.contains("landslide") || lower.contains("भूस्खलन") || lower.contains("पहाड़ गिरना")) return LANDSLIDE;
        if (lower.contains("earthquake") || lower.contains("भूकंप") || lower.contains("भूचाल")) return EARTHQUAKE;
        if (lower.contains("forest fire") || lower.contains("दावानल") || lower.contains("जंगल की आग")) return FOREST_FIRE;
        if (lower.contains("fire") || lower.contains("आग") || lower.contains("अग्नि")) return FIRE;
        if (lower.contains("cyclone") || lower.contains("चक्रवात") || lower.contains("तूफान") || lower.contains("तूफ़ान")) return CYCLONE;
        if (lower.contains("lightning") || lower.contains("आकाशीय बिजली") || lower.contains("वज्रपात") || lower.contains("बिजली गिरना")) return LIGHTNING;
        if (lower.contains("thunderstorm") || lower.contains("आंधी") || lower.contains("गरज")) return THUNDERSTORM;
        if (lower.contains("heatwave") || lower.contains("हीटवेव") || lower.contains("लू") || lower.contains("भीषण गर्मी")) return HEATWAVE;
        if (lower.contains("cold wave") || lower.contains("कोल्डवेव") || lower.contains("शीतलहर") || lower.contains("कड़ाके की ठंड")) return COLD_WAVE;
        if (lower.contains("collapse") || lower.contains("इमारत गिरना") || lower.contains("भवन ढहना")) return BUILDING_COLLAPSE;
        if (lower.contains("chemical") || lower.contains("रासायनिक रिसाव") || lower.contains("गैस रिसाव")) return CHEMICAL_INCIDENT;
        if (lower.contains("industrial") || lower.contains("फैक्ट्री दुर्घटना") || lower.contains("औद्योगिक")) return INDUSTRIAL_ACCIDENT;
        if (lower.contains("road") || lower.contains("दुर्घटना") || lower.contains("सड़क हादसा")) return ROAD_EMERGENCY;
        return GENERAL_PUBLIC_SAFETY;
    }
}
