package in.sachetsaarthi.voice.validation;

import in.sachetsaarthi.voice.config.VoiceProperties;
import in.sachetsaarthi.voice.domain.AudioFormat;
import in.sachetsaarthi.voice.exception.InvalidAudioException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class AudioValidationServiceTest {

    private AudioValidationService validationService;

    @BeforeEach
    void setUp() {
        VoiceProperties props = new VoiceProperties();
        props.setMaxFileSizeMb(5);
        validationService = new AudioValidationService(props);
    }

    @Test
    @DisplayName("Validates valid RIFF WAV audio bytes")
    void validatesValidWav() {
        byte[] wav = new byte[44];
        wav[0] = 0x52; wav[1] = 0x49; wav[2] = 0x46; wav[3] = 0x46; // RIFF
        AudioFormat format = validationService.validate(wav, "test.wav", "audio/wav");
        assertEquals(AudioFormat.WAV, format);
    }

    @Test
    @DisplayName("Rejects empty audio byte array")
    void rejectsEmptyAudio() {
        assertThrows(InvalidAudioException.class, () ->
                validationService.validate(new byte[0], "test.wav", "audio/wav")
        );
    }

    @Test
    @DisplayName("Rejects audio file exceeding maximum configured size")
    void rejectsOversizedAudio() {
        byte[] oversized = new byte[6 * 1024 * 1024]; // 6MB > 5MB limit
        assertThrows(InvalidAudioException.class, () ->
                validationService.validate(oversized, "test.wav", "audio/wav")
        );
    }

    @Test
    @DisplayName("Validates valid WebM container audio bytes with EBML marker")
    void validatesValidWebm() {
        byte[] webm = new byte[32];
        webm[0] = 0x1A; webm[1] = 0x45; webm[2] = (byte) 0xDF; webm[3] = (byte) 0xA3; // EBML marker
        AudioFormat format = validationService.validate(webm, "query.webm", "audio/webm");
        assertEquals(AudioFormat.WEBM, format);
    }

    @Test
    @DisplayName("Validates valid OGG container audio bytes with OggS marker")
    void validatesValidOgg() {
        byte[] ogg = new byte[32];
        ogg[0] = 0x4F; ogg[1] = 0x67; ogg[2] = 0x67; ogg[3] = 0x53; // OggS
        AudioFormat format = validationService.validate(ogg, "voice.ogg", "audio/ogg");
        assertEquals(AudioFormat.OGG, format);
    }

    @Test
    @DisplayName("Rejects text file disguised with .wav extension")
    void rejectsDisguisedNonAudio() {
        byte[] fakeWav = "echo hello world script disguised as audio".getBytes();
        assertThrows(InvalidAudioException.class, () ->
                validationService.validate(fakeWav, "malicious.wav", "audio/wav")
        );
    }

    @Test
    @DisplayName("Rejects text file disguised with .webm extension")
    void rejectsDisguisedWebm() {
        byte[] fakeWebm = "this is not webm data".getBytes();
        assertThrows(InvalidAudioException.class, () ->
                validationService.validate(fakeWebm, "query.webm", "audio/webm")
        );
    }
}
