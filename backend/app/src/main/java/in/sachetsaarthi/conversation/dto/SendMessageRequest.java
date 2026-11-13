package in.sachetsaarthi.conversation.dto;

import com.fasterxml.jackson.annotation.JsonAlias;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record SendMessageRequest(
        @NotBlank @Size(max = 2000) @JsonAlias({"question", "text"}) String message,
        @JsonAlias("language") String preferredLanguage
) {}
