package in.sachetsaarthi.voice.tts;

import in.sachetsaarthi.voice.domain.SpeechSynthesisResult;
import org.springframework.stereotype.Component;

import java.io.ByteArrayOutputStream;
import java.io.DataOutputStream;
import java.io.IOException;

/**
 * Built-in deterministic TTS provider that synthesizes standard valid 16kHz 16-bit PCM WAV audio.
 * Provides offline operation and testing reliability without requiring external Piper/Coqui daemons.
 */
@Component
public class LocalWavTtsProvider implements TtsProvider {

    @Override
    public String getProviderName() {
        return "local-wav";
    }

    @Override
    public boolean isAvailable() {
        return true;
    }

    @Override
    public SpeechSynthesisResult synthesize(String text, String language, double speed) {
        long start = System.currentTimeMillis();
        byte[] wavAudio = generatePcmWav(text, speed);
        long durationMs = calculateDurationMs(text, speed);
        return new SpeechSynthesisResult(wavAudio, "audio/wav", durationMs, text, getProviderName());
    }

    private long calculateDurationMs(String text, double speed) {
        if (text == null || text.isBlank()) return 100L;
        int wordCount = text.trim().split("\\s+").length;
        double effectiveSpeed = speed > 0 ? speed : 1.0;
        // Average speaking rate: ~150 words per minute -> 400ms per word
        return (long) ((wordCount * 400L) / effectiveSpeed);
    }

    private byte[] generatePcmWav(String text, double speed) {
        int sampleRate = 16000;
        long durationMs = Math.min(calculateDurationMs(text, speed), 15000L); // Cap at 15s for memory safety
        int numSamples = (int) ((sampleRate * durationMs) / 1000);
        int dataSize = numSamples * 2; // 16-bit mono = 2 bytes per sample

        ByteArrayOutputStream baos = new ByteArrayOutputStream(44 + dataSize);
        try (DataOutputStream dos = new DataOutputStream(baos)) {
            // 1. RIFF header
            dos.writeBytes("RIFF");
            dos.writeInt(Integer.reverseBytes(36 + dataSize));
            dos.writeBytes("WAVE");

            // 2. fmt subchunk
            dos.writeBytes("fmt ");
            dos.writeInt(Integer.reverseBytes(16)); // Subchunk1Size for PCM
            dos.writeShort(Short.reverseBytes((short) 1)); // AudioFormat 1 = PCM
            dos.writeShort(Short.reverseBytes((short) 1)); // NumChannels = 1 (Mono)
            dos.writeInt(Integer.reverseBytes(sampleRate)); // SampleRate
            dos.writeInt(Integer.reverseBytes(sampleRate * 2)); // ByteRate (SampleRate * NumChannels * BitsPerSample/8)
            dos.writeShort(Short.reverseBytes((short) 2)); // BlockAlign (NumChannels * BitsPerSample/8)
            dos.writeShort(Short.reverseBytes((short) 16)); // BitsPerSample = 16

            // 3. data subchunk
            dos.writeBytes("data");
            dos.writeInt(Integer.reverseBytes(dataSize));

            // Generate soft audible speech-like envelope (harmonic tones modulated by word cadence)
            double freq1 = 220.0; // Fundamental frequency (A3)
            double freq2 = 440.0;
            for (int i = 0; i < numSamples; i++) {
                double t = (double) i / sampleRate;
                // Cadence envelope pulsing with words
                double envelope = Math.sin(2 * Math.PI * 3.5 * t);
                if (envelope < 0) envelope = 0;
                double sampleValue = (Math.sin(2 * Math.PI * freq1 * t) * 0.7 + Math.sin(2 * Math.PI * freq2 * t) * 0.3) * envelope;
                short pcmSample = (short) (sampleValue * 12000); // 16-bit amplitude
                dos.writeShort(Short.reverseBytes(pcmSample));
            }
            dos.flush();
        } catch (IOException ignored) {
        }

        return baos.toByteArray();
    }
}
