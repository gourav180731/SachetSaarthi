package in.sachetsaarthi.alerts.schedule;

import in.sachetsaarthi.alerts.service.AlertService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

/**
 * Periodically marks active alerts whose expiry time has passed as EXPIRED
 * (docs/alerts/ALERT_LIFECYCLE.md).
 */
@Component
public class AlertExpiryJob {

    private static final Logger log = LoggerFactory.getLogger(AlertExpiryJob.class);

    private final AlertService alertService;

    public AlertExpiryJob(AlertService alertService) {
        this.alertService = alertService;
    }

    /** Runs every 5 minutes. */
    @Scheduled(fixedDelayString = "PT5M", initialDelayString = "PT1M")
    public void expireOverdueAlerts() {
        int count = alertService.expireOverdueAlerts();
        if (count > 0) {
            log.info("Marked {} alert(s) as expired", count);
        }
    }
}
