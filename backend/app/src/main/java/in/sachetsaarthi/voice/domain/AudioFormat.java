package in.sachetsaarthi.voice.domain;

import java.util.Locale;

/**
 * Supported audio formats for citizen voice input.
 */
public enum AudioFormat {
    WAV("audio/wav", "wav"),
    MP3("audio/mpeg", "mp3"),
    OGG("audio/ogg", "ogg"),
    WEBM("audio/webm", "webm"),
    M4A("audio/mp4", "m4a"),
    FLAC("audio/flac", "flac");

    private final String mimeType;
    private final String extension;

    AudioFormat(String mimeType, String extension) {
        this.mimeType = mimeType;
        this.extension = extension;
    }

    public String getMimeType() {
        return mimeType;
    }

    public String getExtension() {
        return extension;
    }

    public static AudioFormat fromMimeType(String mimeType) {
        if (mimeType == null) return null;
        String lower = mimeType.toLowerCase(Locale.ROOT);
        if (lower.contains("wav")) return WAV;
        if (lower.contains("mpeg") || lower.contains("mp3")) return MP3;
        if (lower.contains("ogg")) return OGG;
        if (lower.contains("webm")) return WEBM;
        if (lower.contains("mp4") || lower.contains("m4a")) return M4A;
        if (lower.contains("flac")) return FLAC;
        return null;
    }

    public static AudioFormat fromFilename(String filename) {
        if (filename == null) return null;
        String lower = filename.toLowerCase(Locale.ROOT);
        if (lower.endsWith(".wav")) return WAV;
        if (lower.endsWith(".mp3")) return MP3;
        if (lower.endsWith(".ogg")) return OGG;
        if (lower.endsWith(".webm")) return WEBM;
        if (lower.endsWith(".m4a") || lower.endsWith(".mp4")) return M4A;
        if (lower.endsWith(".flac")) return FLAC;
        return null;
    }
}
