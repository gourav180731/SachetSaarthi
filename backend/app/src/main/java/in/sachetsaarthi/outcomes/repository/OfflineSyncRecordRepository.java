package in.sachetsaarthi.outcomes.repository;

import in.sachetsaarthi.outcomes.domain.OfflineSyncRecord;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;
import java.util.UUID;

@Repository
public interface OfflineSyncRecordRepository extends JpaRepository<OfflineSyncRecord, UUID> {
    Optional<OfflineSyncRecord> findByIdempotencyKey(String idempotencyKey);
}
