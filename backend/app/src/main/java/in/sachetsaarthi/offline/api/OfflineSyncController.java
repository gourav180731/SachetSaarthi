package in.sachetsaarthi.offline.api;

import in.sachetsaarthi.offline.domain.OfflineEmergencyPack;
import in.sachetsaarthi.offline.domain.OfflinePackManifest;
import in.sachetsaarthi.offline.service.OfflineSyncService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.time.Instant;
import java.util.Map;

/**
 * REST controller for offline emergency pack synchronization, manifest queries, and pack validation.
 */
@RestController
@RequestMapping("/api/v1/offline")
public class OfflineSyncController {

    private final OfflineSyncService offlineSyncService;

    public OfflineSyncController(OfflineSyncService offlineSyncService) {
        this.offlineSyncService = offlineSyncService;
    }

    @GetMapping("/manifest")
    public ResponseEntity<OfflinePackManifest> getManifest() {
        return ResponseEntity.ok(offlineSyncService.getManifest());
    }

    @GetMapping("/packs/{packId}")
    public ResponseEntity<OfflineEmergencyPack> getPack(@PathVariable String packId) {
        return offlineSyncService.getPack(packId)
                .map(ResponseEntity::ok)
                .orElseGet(() -> ResponseEntity.notFound().build());
    }

    @PostMapping("/verify")
    public ResponseEntity<Map<String, Object>> verifyPack(@RequestBody Map<String, String> payload) {
        String packId = payload.get("packId");
        String checksum = payload.get("checksum");
        String downloadedAtStr = payload.get("downloadedAt");

        Instant downloadedAt = null;
        if (downloadedAtStr != null && !downloadedAtStr.isBlank()) {
            try {
                downloadedAt = Instant.parse(downloadedAtStr);
            } catch (Exception ignored) {
            }
        }

        OfflineSyncService.PackVerificationStatus status = offlineSyncService.verifyClientPack(packId, checksum, downloadedAt);
        return ResponseEntity.ok(Map.of(
                "packId", packId != null ? packId : "",
                "status", status.name(),
                "verifiedAt", Instant.now().toString()
        ));
    }
}
