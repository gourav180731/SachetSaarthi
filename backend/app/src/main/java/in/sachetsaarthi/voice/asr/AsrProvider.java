package in.sachetsaarthi.voice.asr;

import in.sachetsaarthi.voice.domain.AudioFormat;
import in.sachetsaarthi.voice.domain.TranscriptionResult;

/**
 * Provider SPI for Speech-to-Text (ASR) engines.
 */
public interface AsrProvider {
    String getProviderName();
    boolean isAvailable();
    TranscriptionResult transcribe(byte[] audioData, AudioFormat format, String languageHint);
}
