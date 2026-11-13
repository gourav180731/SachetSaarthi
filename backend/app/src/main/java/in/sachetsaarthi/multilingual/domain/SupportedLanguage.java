package in.sachetsaarthi.multilingual.domain;

/**
 * Standard Indian languages supported by SachetSaarthi's multilingual intelligence engine.
 */
public enum SupportedLanguage {
    EN("en", "English", "English", true, ReadinessLevel.PRODUCTION_READY),
    HI("hi", "Hindi", "हिन्दी", true, ReadinessLevel.PRODUCTION_READY),
    MAI("mai", "Maithili", "मैथिली", true, ReadinessLevel.EXPERIMENTAL),
    BN("bn", "Bengali", "বাংলা", false, ReadinessLevel.FUTURE_INTEGRATION),
    MR("mr", "Marathi", "मराठी", false, ReadinessLevel.FUTURE_INTEGRATION),
    TA("ta", "Tamil", "தமிழ்", false, ReadinessLevel.FUTURE_INTEGRATION),
    TE("te", "Telugu", "తెలుగు", false, ReadinessLevel.FUTURE_INTEGRATION),
    GU("gu", "Gujarati", "ગુજરાતી", false, ReadinessLevel.FUTURE_INTEGRATION),
    OR("or", "Odia", "ଓଡ଼ିଆ", false, ReadinessLevel.FUTURE_INTEGRATION),
    PA("pa", "Punjabi", "ਪੰਜਾਬੀ", false, ReadinessLevel.FUTURE_INTEGRATION),
    KN("kn", "Kannada", "ಕನ್ನಡ", false, ReadinessLevel.FUTURE_INTEGRATION),
    ML("ml", "Malayalam", "മലയാളം", false, ReadinessLevel.FUTURE_INTEGRATION),
    AS("as", "Assamese", "অসমীয়া", false, ReadinessLevel.FUTURE_INTEGRATION),
    KS("ks", "Kashmiri", "کٲشُر", false, ReadinessLevel.FUTURE_INTEGRATION),
    KOK("kok", "Konkani", "कोंकणी", false, ReadinessLevel.FUTURE_INTEGRATION),
    SA("sa", "Sanskrit", "संस्कृतम्", false, ReadinessLevel.FUTURE_INTEGRATION),
    SD("sd", "Sindhi", "سنڌي", false, ReadinessLevel.FUTURE_INTEGRATION),
    DOI("doi", "Dogri", "डोगरी", false, ReadinessLevel.FUTURE_INTEGRATION),
    MNI("mni", "Manipuri", "মৈতৈলোন্", false, ReadinessLevel.FUTURE_INTEGRATION),
    BRX("brx", "Bodo", "बर'", false, ReadinessLevel.FUTURE_INTEGRATION),
    SAT("sat", "Santali", "ᱥᱟᱱᱛᱟᱲᱤ", false, ReadinessLevel.FUTURE_INTEGRATION),
    NE("ne", "Nepali", "नेपाली", false, ReadinessLevel.FUTURE_INTEGRATION);

    public enum ReadinessLevel {
        PRODUCTION_READY,
        EXPERIMENTAL,
        FUTURE_INTEGRATION
    }

    private final String code;
    private final String englishName;
    private final String nativeName;
    private final boolean active;
    private final ReadinessLevel readinessLevel;

    SupportedLanguage(String code, String englishName, String nativeName, boolean active, ReadinessLevel readinessLevel) {
        this.code = code;
        this.englishName = englishName;
        this.nativeName = nativeName;
        this.active = active;
        this.readinessLevel = readinessLevel;
    }

    public String getCode() { return code; }
    public String getEnglishName() { return englishName; }
    public String getNativeName() { return nativeName; }
    public boolean isActive() { return active; }
    public ReadinessLevel getReadinessLevel() { return readinessLevel; }

    public static SupportedLanguage fromCode(String code) {
        if (code == null) return HI;
        String clean = code.trim().toLowerCase();
        for (SupportedLanguage lang : values()) {
            if (lang.code.equalsIgnoreCase(clean) || clean.startsWith(lang.code)) {
                return lang;
            }
        }
        return HI;
    }
}
