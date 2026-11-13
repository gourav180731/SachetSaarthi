package in.sachetsaarthi.knowledge.dto;

import jakarta.validation.constraints.NotBlank;

/**
 * Request to approve or reject a knowledge document.
 */
public record ApprovalRequest(
        @NotBlank String actor,
        String reason
) {
}
