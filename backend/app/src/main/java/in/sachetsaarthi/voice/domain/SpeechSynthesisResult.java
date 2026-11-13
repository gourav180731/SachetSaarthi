package in.sachetsaarthi.voice.domain;

/**
 * Result returned by a TTS Speech Synthesis provider.
 */
public record SpeechSynthesisResult(
        byte[] audioData,
        String mimeType,
        long durationMs,
        String sanitizedText,
        String provider
) {
    public int sizeBytes() {
        return audioData != null ? audioData.length : 0;
    }
}
