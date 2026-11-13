package in.sachetsaarthi.ai.config;

import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
@ConfigurationProperties(prefix = "sachetsaarthi.ai")
public class AiProperties {

    private int maxQuestionLength = 2000;
    private int maxContextChars = 8000;
    private int retrievalTopK = 5;
    private boolean logQuestions = false;

    private Llm llm = new Llm();

    public int getMaxQuestionLength() { return maxQuestionLength; }
    public void setMaxQuestionLength(int maxQuestionLength) { this.maxQuestionLength = maxQuestionLength; }
    public int getMaxContextChars() { return maxContextChars; }
    public void setMaxContextChars(int maxContextChars) { this.maxContextChars = maxContextChars; }
    public int getRetrievalTopK() { return retrievalTopK; }
    public void setRetrievalTopK(int retrievalTopK) { this.retrievalTopK = retrievalTopK; }
    public boolean isLogQuestions() { return logQuestions; }
    public void setLogQuestions(boolean logQuestions) { this.logQuestions = logQuestions; }
    public Llm getLlm() { return llm; }
    public void setLlm(Llm llm) { this.llm = llm; }

    public static class Llm {
        private String provider = "ollama";
        private boolean enabled = true;
        private int timeoutSeconds = 60;
        private int maxTokens = 512;
        private double temperature = 0.2;
        private Ollama ollama = new Ollama();

        public String getProvider() { return provider; }
        public void setProvider(String provider) { this.provider = provider; }
        public boolean isEnabled() { return enabled; }
        public void setEnabled(boolean enabled) { this.enabled = enabled; }
        public int getTimeoutSeconds() { return timeoutSeconds; }
        public void setTimeoutSeconds(int timeoutSeconds) { this.timeoutSeconds = timeoutSeconds; }
        public int getMaxTokens() { return maxTokens; }
        public void setMaxTokens(int maxTokens) { this.maxTokens = maxTokens; }
        public double getTemperature() { return temperature; }
        public void setTemperature(double temperature) { this.temperature = temperature; }
        public Ollama getOllama() { return ollama; }
        public void setOllama(Ollama ollama) { this.ollama = ollama; }
    }

    public static class Ollama {
        private String baseUrl = "http://localhost:11434";
        private String model = "qwen2.5:3b";

        public String getBaseUrl() { return baseUrl; }
        public void setBaseUrl(String baseUrl) { this.baseUrl = baseUrl; }
        public String getModel() { return model; }
        public void setModel(String model) { this.model = model; }
    }
}