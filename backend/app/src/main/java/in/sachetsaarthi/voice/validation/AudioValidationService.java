package in.sachetsaarthi.voice.validation;

import in.sachetsaarthi.voice.config.VoiceProperties;
import in.sachetsaarthi.voice.domain.AudioFormat;
import in.sachetsaarthi.voice.exception.InvalidAudioException;
import org.springframework.stereotype.Service;

import java.util.Arrays;

/**
 * Validates citizen audio input (format, size, magic bytes) before passing to ASR engines.
 */
@Service
public class AudioValidationService {

    private final VoiceProperties properties;

    public AudioValidationService(VoiceProperties properties) {
        this.properties = properties;
    }

    public AudioFormat validate(byte[] audioBytes, String filename, String declaredMimeType) {
        if (audioBytes == null || audioBytes.length == 0) {
            throw new InvalidAudioException("Audio data cannot be empty.");
        }

        long maxBytes = properties.getMaxFileSizeMb() * 1024L * 1024L;
        if (audioBytes.length > maxBytes) {
            throw new InvalidAudioException("Audio file exceeds maximum allowed size of " + properties.getMaxFileSizeMb() + " MB.");
        }

        // Minimum audio payload check (at least 12 bytes for container header)
        if (audioBytes.length < 12) {
            throw new InvalidAudioException("Audio data is too small to be a valid audio stream.");
        }

        AudioFormat format = detectFormatFromMagicBytes(audioBytes);
        if (format == null) {
            format = AudioFormat.fromMimeType(declaredMimeType);
        }
        if (format == null) {
            format = AudioFormat.fromFilename(filename);
        }

        if (format == null) {
            throw new InvalidAudioException("Unsupported audio format. Supported formats are WAV, MP3, OGG, WEBM, M4A, FLAC.");
        }

        // Validate magic bytes to defend against disguised non-audio files
        validateMagicBytes(audioBytes, format);

        return format;
    }

    private AudioFormat detectFormatFromMagicBytes(byte[] bytes) {
        if (bytes.length >= 4 && bytes[0] == 0x52 && bytes[1] == 0x49 && bytes[2] == 0x46 && bytes[3] == 0x46) {
            return AudioFormat.WAV;
        }
        if (bytes.length >= 3 && bytes[0] == 0x49 && bytes[1] == 0x44 && bytes[2] == 0x33) {
            return AudioFormat.MP3;
        }
        if (bytes.length >= 4 && bytes[0] == 0x4F && bytes[1] == 0x67 && bytes[2] == 0x67 && bytes[3] == 0x53) {
            return AudioFormat.OGG;
        }
        if (bytes.length >= 4 && bytes[0] == 0x66 && bytes[1] == 0x4C && bytes[2] == 0x61 && bytes[3] == 0x43) {
            return AudioFormat.FLAC;
        }
        if (bytes.length >= 4 && bytes[0] == 0x1A && bytes[1] == 0x45 && bytes[2] == (byte) 0xDF && bytes[3] == (byte) 0xA3) {
            return AudioFormat.WEBM;
        }
        if (bytes.length >= 8 && bytes[4] == 0x66 && bytes[5] == 0x74 && bytes[6] == 0x79 && bytes[7] == 0x70) {
            return AudioFormat.M4A;
        }
        return null;
    }

    private void validateMagicBytes(byte[] bytes, AudioFormat format) {
        switch (format) {
            case WAV -> {
                if (bytes.length < 12 || bytes[0] != 0x52 || bytes[1] != 0x49 || bytes[2] != 0x46 || bytes[3] != 0x46) {
                    throw new InvalidAudioException("Corrupt or invalid WAV header: RIFF marker missing.");
                }
            }
            case OGG -> {
                if (bytes.length < 4 || bytes[0] != 0x4F || bytes[1] != 0x67 || bytes[2] != 0x67 || bytes[3] != 0x53) {
                    throw new InvalidAudioException("Corrupt or invalid OGG header: OggS marker missing.");
                }
            }
            case FLAC -> {
                if (bytes.length < 4 || bytes[0] != 0x66 || bytes[1] != 0x4C || bytes[2] != 0x61 || bytes[3] != 0x43) {
                    throw new InvalidAudioException("Corrupt or invalid FLAC header: fLaC marker missing.");
                }
            }
            case WEBM -> {
                if (bytes.length < 4 || bytes[0] != 0x1A || bytes[1] != 0x45 || bytes[2] != (byte) 0xDF || bytes[3] != (byte) 0xA3) {
                    throw new InvalidAudioException("Corrupt or invalid WEBM header: EBML marker missing.");
                }
            }
            default -> {
                // MP3 and M4A header checks permitted if format match
            }
        }
    }
}
