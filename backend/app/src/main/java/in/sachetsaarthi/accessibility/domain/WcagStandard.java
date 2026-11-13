package in.sachetsaarthi.accessibility.domain;

/**
 * WCAG 2.1 Level AA requirement item and adherence status.
 */
public record WcagStandard(
        String principle,
        String criterion,
        String level,
        String status,
        String implementationNote
) {
}
