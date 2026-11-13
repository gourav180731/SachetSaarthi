package in.sachetsaarthi.alerts.repository;

import in.sachetsaarthi.alerts.domain.AlertHistory;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.UUID;

public interface AlertHistoryRepository extends JpaRepository<AlertHistory, UUID> {

    List<AlertHistory> findByAlertIdOrderByChangedAtAsc(UUID alertId);
}
