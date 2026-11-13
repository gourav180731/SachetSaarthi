package in.sachetsaarthi.outcomes.api;

import in.sachetsaarthi.cases.domain.CaseCategory;
import in.sachetsaarthi.cases.domain.CaseChannel;
import in.sachetsaarthi.cases.domain.CasePriority;
import in.sachetsaarthi.cases.domain.RescueCase;
import in.sachetsaarthi.outcomes.service.OfflineSyncCoordinatorService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.Instant;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/sync")
@CrossOrigin(origins = "*")
public class DistressSyncController {

    private final OfflineSyncCoordinatorService syncService;

    public DistressSyncController(OfflineSyncCoordinatorService syncService) {
        this.syncService = syncService;
    }

    @PostMapping("/distress")
    public ResponseEntity<OfflineSyncCoordinatorService.SyncResult> syncDistressCase(
            @RequestBody SyncDistressRequest request) {

        RescueCase c = new RescueCase();
        c.setId(UUID.randomUUID());
        c.setIncidentId(request.incidentId());
        c.setChannel(CaseChannel.OFFLINE_SYNC);
        c.setCategory(request.category() != null ? request.category() : CaseCategory.OTHER);
        c.setPriority(request.priority());
        c.setCitizenName(request.citizenName());
        c.setCitizenPhoneMasked(request.citizenPhone());
        c.setLocationLatitude(request.latitude());
        c.setLocationLongitude(request.longitude());
        c.setLocationDescription(request.locationDescription());
        c.setLandmark(request.landmark());
        c.setAdminArea(request.adminArea());
        c.setAffectedPeopleCount(request.affectedPeopleCount() != null ? request.affectedPeopleCount() : 1);
        c.setVulnerablePeopleDetails(request.vulnerablePeopleDetails());
        c.setSituationDescription(request.situationDescription());

        OfflineSyncCoordinatorService.SyncResult result = syncService.syncOfflineDistressCase(
                request.clientDeviceId() != null ? request.clientDeviceId() : "PWA-CLIENT",
                request.idempotencyKey(),
                request.clientCreatedAt() != null ? request.clientCreatedAt() : Instant.now(),
                c
        );
        return ResponseEntity.ok(result);
    }

    public record SyncDistressRequest(
            String clientDeviceId,
            String idempotencyKey,
            Instant clientCreatedAt,
            UUID incidentId,
            CaseCategory category,
            CasePriority priority,
            String citizenName,
            String citizenPhone,
            Double latitude,
            Double longitude,
            String locationDescription,
            String landmark,
            String adminArea,
            Integer affectedPeopleCount,
            String vulnerablePeopleDetails,
            String situationDescription
    ) {}
}
