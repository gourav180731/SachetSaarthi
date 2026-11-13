package in.sachetsaarthi.notification.provider;

import in.sachetsaarthi.notification.domain.CitizenNotification;
import in.sachetsaarthi.notification.domain.PushSubscriptionRequest;

/**
 * Service Provider Interface for dispatching Web Push notifications.
 */
public interface WebPushProvider {
    boolean sendNotification(PushSubscriptionRequest subscription, CitizenNotification notification);
}
