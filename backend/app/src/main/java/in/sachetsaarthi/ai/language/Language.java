package in.sachetsaarthi.ai.language;

/**
 * Supported response languages.
 *
 * <p>Language detection is heuristic and must not be overstated (see AI_KNOWN_LIMITATIONS).</p>
 */
public enum Language {
    EN("en", "English"),
    HI("hi", "Hindi"),
    MA("mai", "Maithili"),
    UNKNOWN("und", "Unknown");

    private final String code;
    private final String displayName;

    Language(String code, String displayName) {
        this.code = code;
        this.displayName = displayName;
    }

    public String code() {
        return code;
    }

    public String displayName() {
        return displayName;
    }

    public static Language fromCode(String code) {
        if (code == null) return UNKNOWN;
        String c = code.trim().toLowerCase();
        for (Language l : values()) {
            if (l.code.equals(c) || l.name().equalsIgnoreCase(c)) return l;
        }
        if (c.startsWith("hi")) return HI;
        if (c.startsWith("ma") || c.equals("mai") || c.equals("mt")) return MA;
        if (c.startsWith("en")) return EN;
        return UNKNOWN;
    }
}