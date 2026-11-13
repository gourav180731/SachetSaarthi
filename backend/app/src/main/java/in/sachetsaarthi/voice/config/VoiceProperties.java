package in.sachetsaarthi.voice.config;

import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Configuration;

/**
 * Configuration properties for Voice Engine (ASR & TTS).
 */
@Configuration
@ConfigurationProperties(prefix = "sachetsaarthi.voice")
public class VoiceProperties {

    private boolean enabled = true;
    private long maxFileSizeMb = 25;
    private int maxDurationSeconds = 60;
    private double minConfidenceThreshold = 0.50;

    private Asr asr = new Asr();
    private Tts tts = new Tts();

    public static class Asr {
        private String provider = "local"; // local, whisper-http, mock
        private String whisperEndpoint = "http://localhost:8000/v1/audio/transcriptions";
        private String defaultModel = "whisper-base";
        private int timeoutSeconds = 15;

        public String getProvider() { return provider; }
        public void setProvider(String provider) { this.provider = provider; }
        public String getWhisperEndpoint() { return whisperEndpoint; }
        public void setWhisperEndpoint(String whisperEndpoint) { this.whisperEndpoint = whisperEndpoint; }
        public String getDefaultModel() { return defaultModel; }
        public void setDefaultModel(String defaultModel) { this.defaultModel = defaultModel; }
        public int getTimeoutSeconds() { return timeoutSeconds; }
        public void setTimeoutSeconds(int timeoutSeconds) { this.timeoutSeconds = timeoutSeconds; }
    }

    public static class Tts {
        private String provider = "local"; // local, piper-http, mock
        private String piperEndpoint = "http://localhost:5000";
        private double defaultSpeed = 1.0;
        private int maxCharactersPerSegment = 500;
        private int timeoutSeconds = 15;

        public String getProvider() { return provider; }
        public void setProvider(String provider) { this.provider = provider; }
        public String getPiperEndpoint() { return piperEndpoint; }
        public void setPiperEndpoint(String piperEndpoint) { this.piperEndpoint = piperEndpoint; }
        public double getDefaultSpeed() { return defaultSpeed; }
        public void setDefaultSpeed(double defaultSpeed) { this.defaultSpeed = defaultSpeed; }
        public int getMaxCharactersPerSegment() { return maxCharactersPerSegment; }
        public void setMaxCharactersPerSegment(int maxCharactersPerSegment) { this.maxCharactersPerSegment = maxCharactersPerSegment; }
        public int getTimeoutSeconds() { return timeoutSeconds; }
        public void setTimeoutSeconds(int timeoutSeconds) { this.timeoutSeconds = timeoutSeconds; }
    }

    public boolean isEnabled() { return enabled; }
    public void setEnabled(boolean enabled) { this.enabled = enabled; }
    public long getMaxFileSizeMb() { return maxFileSizeMb; }
    public void setMaxFileSizeMb(long maxFileSizeMb) { this.maxFileSizeMb = maxFileSizeMb; }
    public int getMaxDurationSeconds() { return maxDurationSeconds; }
    public void setMaxDurationSeconds(int maxDurationSeconds) { this.maxDurationSeconds = maxDurationSeconds; }
    public double getMinConfidenceThreshold() { return minConfidenceThreshold; }
    public void setMinConfidenceThreshold(double minConfidenceThreshold) { this.minConfidenceThreshold = minConfidenceThreshold; }
    public Asr getAsr() { return asr; }
    public void setAsr(Asr asr) { this.asr = asr; }
    public Tts getTts() { return tts; }
    public void setTts(Tts tts) { this.tts = tts; }
}
