package in.sachetsaarthi.voice.dto;

import jakarta.validation.constraints.NotBlank;

public record SpeakRequest(
        @NotBlank(message = "Text cannot be blank")
        String text,
        String language,
        Double speed
) {}
