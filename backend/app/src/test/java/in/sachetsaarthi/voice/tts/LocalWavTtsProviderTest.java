package in.sachetsaarthi.voice.tts;

import in.sachetsaarthi.voice.domain.SpeechSynthesisResult;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class LocalWavTtsProviderTest {

    @Test
    @DisplayName("Synthesizes standard valid PCM RIFF WAV audio bytes")
    void synthesizesValidWav() {
        LocalWavTtsProvider provider = new LocalWavTtsProvider();
        SpeechSynthesisResult res = provider.synthesize("Stay safe and move to higher ground.", "en", 1.0);

        assertNotNull(res);
        assertEquals("audio/wav", res.mimeType());
        assertTrue(res.sizeBytes() > 44);

        byte[] bytes = res.audioData();
        // Check RIFF header
        assertEquals('R', (char) bytes[0]);
        assertEquals('I', (char) bytes[1]);
        assertEquals('F', (char) bytes[2]);
        assertEquals('F', (char) bytes[3]);

        // Check WAVE marker at byte 8
        assertEquals('W', (char) bytes[8]);
        assertEquals('A', (char) bytes[9]);
        assertEquals('V', (char) bytes[10]);
        assertEquals('E', (char) bytes[11]);
    }
}
