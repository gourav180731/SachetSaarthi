package in.sachetsaarthi.voice.domain;

/**
 * Result returned by an ASR Speech Recognition provider.
 */
public record TranscriptionResult(
        String text,
        String language,
        double confidence,
        long latencyMs,
        boolean lowConfidence,
        String provider
) {
    public static TranscriptionResult empty(String provider) {
        return new TranscriptionResult("", "unknown", 0.0, 0L, true, provider);
    }
}
