package in.sachetsaarthi.conversation.dto;

import jakarta.validation.constraints.NotBlank;

public record UpdateLanguageRequest(
        @NotBlank String preferredLanguage
) {}
