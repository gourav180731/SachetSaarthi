package in.sachetsaarthi.ai.llm;

public record LlmRequest(String systemPrompt, String userPrompt, double temperature, int maxTokens) {}