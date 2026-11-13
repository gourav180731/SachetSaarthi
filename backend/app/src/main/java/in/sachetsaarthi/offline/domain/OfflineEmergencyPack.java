package in.sachetsaarthi.offline.domain;

import in.sachetsaarthi.safety.domain.EmergencyCategory;

import java.time.Instant;
import java.util.List;
import java.util.Map;

/**
 * Self-contained versioned emergency knowledge pack for offline usage.
 */
public record OfflineEmergencyPack(
        String packId,
        EmergencyCategory category,
        String version,
        String sha256Checksum,
        Instant generatedAt,
        int staleAfterHours,
        List<OfflineEmergencyRule> rules,
        Map<String, String> emergencyContacts,
        Map<String, String> localizedTitles
) {
    public boolean isStale(Instant referenceTime) {
        if (referenceTime == null || generatedAt == null) {
            return false;
        }
        return referenceTime.isAfter(generatedAt.plusSeconds((long) staleAfterHours * 3600));
    }
}
