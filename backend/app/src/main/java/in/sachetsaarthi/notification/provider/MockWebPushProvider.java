package in.sachetsaarthi.notification.provider;

import in.sachetsaarthi.notification.domain.CitizenNotification;
import in.sachetsaarthi.notification.domain.PushSubscriptionRequest;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

import java.util.concurrent.atomic.AtomicInteger;

/**
 * In-memory mock Web Push provider for local testing and offline resilience.
 */
@Component
public class MockWebPushProvider implements WebPushProvider {

    private static final Logger log = LoggerFactory.getLogger(MockWebPushProvider.class);
    private final AtomicInteger dispatchCount = new AtomicInteger(0);

    @Override
    public boolean sendNotification(PushSubscriptionRequest subscription, CitizenNotification notification) {
        if (subscription == null || subscription.endpoint() == null || subscription.endpoint().isBlank()) {
            return false;
        }
        dispatchCount.incrementAndGet();
        log.info("Dispatched Web Push notification: id={}, title='{}', endpoint={}",
                notification.notificationId(), notification.title(), subscription.endpoint());
        return true;
    }

    public int getDispatchCount() {
        return dispatchCount.get();
    }

    public void resetDispatchCount() {
        dispatchCount.set(0);
    }
}
