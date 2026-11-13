package in.sachetsaarthi.ai.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

import java.util.UUID;

public record AskRequest(
        @NotBlank @Size(max = 2000) String question,
        UUID alertId,
        String preferredLanguage
) {}