package in.sachetsaarthi.ai.llm;

public interface LlmProvider {
    String id();
    LlmResponse generate(LlmRequest request);
    boolean isAvailable();
    LlmModelDescriptor descriptor();
}