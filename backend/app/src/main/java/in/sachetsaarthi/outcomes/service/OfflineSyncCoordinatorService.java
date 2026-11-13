package in.sachetsaarthi.outcomes.service;

import in.sachetsaarthi.cases.domain.CaseChannel;
import in.sachetsaarthi.cases.domain.RescueCase;
import in.sachetsaarthi.cases.service.RescueCaseService;
import in.sachetsaarthi.outcomes.domain.OfflineSyncRecord;
import in.sachetsaarthi.outcomes.domain.SyncStatus;
import in.sachetsaarthi.outcomes.repository.OfflineSyncRecordRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.Optional;
import java.util.UUID;

@Service
public class OfflineSyncCoordinatorService {

    private final OfflineSyncRecordRepository syncRepository;
    private final RescueCaseService caseService;

    public OfflineSyncCoordinatorService(OfflineSyncRecordRepository syncRepository,
                                         RescueCaseService caseService) {
        this.syncRepository = syncRepository;
        this.caseService = caseService;
    }

    @Transactional
    public SyncResult syncOfflineDistressCase(String clientDeviceId,
                                             String idempotencyKey,
                                             Instant clientCreatedAt,
                                             RescueCase distressCase) {
        // 1. Check idempotency duplicate
        Optional<OfflineSyncRecord> existing = syncRepository.findByIdempotencyKey(idempotencyKey);
        if (existing.isPresent()) {
            OfflineSyncRecord record = existing.get();
            return new SyncResult(
                    record.getSyncStatus(),
                    record.getServerAssignedId(),
                    idempotencyKey,
                    "Duplicate request recognized. Previously synced on " + record.getServerReceivedAt()
            );
        }

        try {
            // 2. Persist new distress case via RescueCaseService
            distressCase.setChannel(CaseChannel.OFFLINE_SYNC);
            RescueCase saved = caseService.reportDistress(
                    distressCase,
                    distressCase.getCitizenName() != null ? distressCase.getCitizenName() : "OFFLINE_CLIENT"
            );

            // 3. Record sync record
            OfflineSyncRecord syncRecord = new OfflineSyncRecord(
                    UUID.randomUUID(),
                    clientDeviceId,
                    idempotencyKey,
                    "DISTRESS_CASE",
                    clientCreatedAt != null ? clientCreatedAt : Instant.now(),
                    SyncStatus.ACKNOWLEDGED,
                    saved.getId(),
                    null
            );
            syncRepository.save(syncRecord);

            return new SyncResult(
                    SyncStatus.ACKNOWLEDGED,
                    saved.getId(),
                    idempotencyKey,
                    "Successfully synchronized distress case " + saved.getCaseNumber()
            );
        } catch (Exception e) {
            OfflineSyncRecord errorRecord = new OfflineSyncRecord(
                    UUID.randomUUID(),
                    clientDeviceId,
                    idempotencyKey,
                    "DISTRESS_CASE",
                    clientCreatedAt != null ? clientCreatedAt : Instant.now(),
                    SyncStatus.ERROR,
                    null,
                    e.getMessage()
            );
            syncRepository.save(errorRecord);

            return new SyncResult(
                    SyncStatus.ERROR,
                    null,
                    idempotencyKey,
                    "Failed to synchronize distress case: " + e.getMessage()
            );
        }
    }

    public record SyncResult(
            SyncStatus status,
            UUID serverAssignedId,
            String idempotencyKey,
            String message
    ) {}
}
