package in.sachetsaarthi.ai.llm;

import java.util.Map;

public record LlmResponse(
        boolean success,
        String text,
        String provider,
        String model,
        String error,
        Map<String, Object> metadata
) {
    public static LlmResponse failure(String provider, String model, String error) {
        return new LlmResponse(false, "", provider, model, error, Map.of());
    }
}