package in.sachetsaarthi.voice.tts;

import in.sachetsaarthi.voice.domain.SpeechSynthesisResult;

/**
 * Provider SPI for Text-to-Speech (TTS) synthesis engines.
 */
public interface TtsProvider {
    String getProviderName();
    boolean isAvailable();
    SpeechSynthesisResult synthesize(String text, String language, double speed);
}
