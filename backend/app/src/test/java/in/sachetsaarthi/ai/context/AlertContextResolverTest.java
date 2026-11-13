package in.sachetsaarthi.ai.context;

import in.sachetsaarthi.alerts.domain.*;
import in.sachetsaarthi.alerts.dto.AlertResponse;
import in.sachetsaarthi.alerts.service.AlertService;
import in.sachetsaarthi.common.error.ResourceNotFoundException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.List;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class AlertContextResolverTest {

    @Mock
    private AlertService alertService;

    private AlertContextResolver resolver;

    @BeforeEach
    void setUp() {
        resolver = new AlertContextResolver(alertService);
    }

    @Test
    void nullAlertIdReturnsNullAndExistsIsTrue() {
        assertThat(resolver.resolve(null)).isNull();
        assertThat(resolver.exists(null)).isTrue();
    }

    @Test
    void nonExistentAlertReturnsNullAndExistsIsFalse() {
        UUID id = UUID.randomUUID();
        when(alertService.getById(id)).thenThrow(new ResourceNotFoundException("Not found"));

        assertThat(resolver.resolve(id)).isNull();
        assertThat(resolver.exists(id)).isFalse();
    }

    @Test
    void activeAlertResolvesCorrectly() {
        UUID id = UUID.randomUUID();
        Instant now = Instant.now();
        AlertResponse response = new AlertResponse(
                id, "CAP-1234", "NDMA", now, AlertStatus.ACTIVE, MessageType.ALERT,
                "Public", "Flood", "MET", Urgency.IMMEDIATE, Severity.SEVERE, Certainty.OBSERVED,
                now.minus(1, ChronoUnit.HOURS), now, now.plus(3, ChronoUnit.HOURS),
                "Flash Flood Alert", "Flooding observed in low-lying sectors", "Move to higher ground",
                "en", "NDMA-SRC", AlertSourceType.CAP_XML, "VALID",
                false,
                List.of(new AlertResponse.AreaResponse("Patna Sector 5", null, null)),
                now, now
        );
        when(alertService.getById(id)).thenReturn(response);

        AlertContext context = resolver.resolve(id);
        assertThat(context).isNotNull();
        assertThat(context.alertId()).isEqualTo(id);
        assertThat(context.officialSource()).isEqualTo("NDMA");
        assertThat(context.capIdentifier()).isEqualTo("CAP-1234");
        assertThat(context.event()).isEqualTo("Flood");
        assertThat(context.headline()).isEqualTo("Flash Flood Alert");
        assertThat(context.instruction()).isEqualTo("Move to higher ground");
        assertThat(context.severity()).isEqualTo("SEVERE");
        assertThat(context.expired()).isFalse();
        assertThat(context.cancelled()).isFalse();
        assertThat(context.geographicAreaSummary()).isEqualTo("Patna Sector 5");
    }

    @Test
    void expiredAlertIsFlaggedAsExpired() {
        UUID id = UUID.randomUUID();
        Instant past = Instant.now().minus(2, ChronoUnit.HOURS);
        AlertResponse response = new AlertResponse(
                id, "SDMA-999", "SDMA", past, AlertStatus.EXPIRED, MessageType.ALERT,
                "Public", "Rain", "MET", Urgency.EXPECTED, Severity.MODERATE, Certainty.LIKELY,
                past.minus(2, ChronoUnit.HOURS), past.minus(1, ChronoUnit.HOURS), past,
                "Heavy Rain Warning", "Rain has subsided", "Remain cautious",
                "en", "SDMA-SRC", AlertSourceType.MANUAL, "VALID",
                true, List.of(), past, past
        );
        when(alertService.getById(id)).thenReturn(response);

        AlertContext context = resolver.resolve(id);
        assertThat(context).isNotNull();
        assertThat(context.expired()).isTrue();
    }

    @Test
    void cancelledAlertIsFlaggedAsCancelled() {
        UUID id = UUID.randomUUID();
        Instant now = Instant.now();
        AlertResponse response = new AlertResponse(
                id, "CAP-555", "NDMA", now, AlertStatus.CANCELLED, MessageType.CANCEL,
                "Public", "Tsunami", "GEO", Urgency.IMMEDIATE, Severity.SEVERE, Certainty.OBSERVED,
                now.minus(1, ChronoUnit.HOURS), now, now.plus(1, ChronoUnit.HOURS),
                "Tsunami Warning Cancelled", "Threat has passed", "Return permitted",
                "en", "NDMA-SRC", AlertSourceType.CAP_XML, "VALID",
                false, List.of(), now, now
        );
        when(alertService.getById(id)).thenReturn(response);

        AlertContext context = resolver.resolve(id);
        assertThat(context).isNotNull();
        assertThat(context.cancelled()).isTrue();
    }
}
