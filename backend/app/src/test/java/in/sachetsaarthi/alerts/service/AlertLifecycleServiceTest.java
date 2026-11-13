package in.sachetsaarthi.alerts.service;

import in.sachetsaarthi.alerts.domain.AlertStatus;
import in.sachetsaarthi.alerts.repository.AlertHistoryRepository;
import in.sachetsaarthi.common.error.ValidationException;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.assertj.core.api.Assertions.assertThatCode;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

@ExtendWith(MockitoExtension.class)
class AlertLifecycleServiceTest {

    @Mock
    private AlertHistoryRepository historyRepository;

    private AlertLifecycleService service() {
        return new AlertLifecycleService(historyRepository);
    }

    @Test
    void allowsDraftToActive() {
        assertThatCode(() -> service().assertTransitionAllowed(AlertStatus.DRAFT, AlertStatus.ACTIVE))
                .doesNotThrowAnyException();
    }

    @Test
    void allowsActiveToExpired() {
        assertThatCode(() -> service().assertTransitionAllowed(AlertStatus.ACTIVE, AlertStatus.EXPIRED))
                .doesNotThrowAnyException();
    }

    @Test
    void allowsActiveToCancelled() {
        assertThatCode(() -> service().assertTransitionAllowed(AlertStatus.ACTIVE, AlertStatus.CANCELLED))
                .doesNotThrowAnyException();
    }

    @Test
    void allowsDraftToCancelled() {
        assertThatCode(() -> service().assertTransitionAllowed(AlertStatus.DRAFT, AlertStatus.CANCELLED))
                .doesNotThrowAnyException();
    }

    @Test
    void allowsValidatedToCancelled() {
        assertThatCode(() -> service().assertTransitionAllowed(AlertStatus.VALIDATED, AlertStatus.CANCELLED))
                .doesNotThrowAnyException();
    }

    @Test
    void rejectsExpiredToActive() {
        assertThatThrownBy(() -> service().assertTransitionAllowed(AlertStatus.EXPIRED, AlertStatus.ACTIVE))
                .isInstanceOf(ValidationException.class);
    }

    @Test
    void rejectsCancelledToActive() {
        assertThatThrownBy(() -> service().assertTransitionAllowed(AlertStatus.CANCELLED, AlertStatus.ACTIVE))
                .isInstanceOf(ValidationException.class);
    }

    @Test
    void rejectsActiveToDraft() {
        assertThatThrownBy(() -> service().assertTransitionAllowed(AlertStatus.ACTIVE, AlertStatus.DRAFT))
                .isInstanceOf(ValidationException.class);
    }
}
