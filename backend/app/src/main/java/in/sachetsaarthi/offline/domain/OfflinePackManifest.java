package in.sachetsaarthi.offline.domain;

import java.time.Instant;
import java.util.List;

/**
 * Manifest index of all available offline emergency guidance packs.
 */
public record OfflinePackManifest(
        String manifestVersion,
        Instant publishedAt,
        List<PackSummary> packs
) {
    public record PackSummary(
            String packId,
            String category,
            String version,
            String sha256Checksum,
            int ruleCount,
            int staleAfterHours
    ) {}
}
