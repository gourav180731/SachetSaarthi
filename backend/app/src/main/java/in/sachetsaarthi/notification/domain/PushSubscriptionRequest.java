package in.sachetsaarthi.notification.domain;

/**
 * Payload for registering a Web Push API subscription from the citizen's browser.
 */
public record PushSubscriptionRequest(
        String endpoint,
        String p256dhKey,
        String authSecret,
        String preferredLanguage
) {
}
