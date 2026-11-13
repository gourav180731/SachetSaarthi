package in.sachetsaarthi.alerts.repository;

import in.sachetsaarthi.alerts.domain.Alert;
import in.sachetsaarthi.alerts.domain.AlertStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.Instant;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface AlertRepository extends JpaRepository<Alert, UUID> {

    Optional<Alert> findByIdentifierAndSender(String identifier, String sender);

    boolean existsByIdentifierAndSender(String identifier, String sender);

    Page<Alert> findByStatus(AlertStatus status, Pageable pageable);

    List<Alert> findByStatusAndExpiryTimeBefore(AlertStatus status, Instant now);

    /**
     * Lists alerts with their areas eagerly fetched, avoiding lazy-initialization errors
     * when mapping to DTOs outside a transaction (open-in-view is disabled).
     */
    @Query(value = "select distinct a from Alert a left join fetch a.areas",
           countQuery = "select count(a) from Alert a")
    Page<Alert> findAllWithAreas(Pageable pageable);

    @Query(value = "select distinct a from Alert a left join fetch a.areas where a.status = :status",
           countQuery = "select count(a) from Alert a where a.status = :status")
    Page<Alert> findByStatusWithAreas(@Param("status") AlertStatus status, Pageable pageable);

    @Query("select a from Alert a left join fetch a.areas where a.id = :id")
    Optional<Alert> findByIdWithAreas(@Param("id") UUID id);
}
