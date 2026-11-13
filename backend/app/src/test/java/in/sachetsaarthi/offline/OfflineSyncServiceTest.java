package in.sachetsaarthi.offline;

import in.sachetsaarthi.offline.domain.OfflineEmergencyPack;
import in.sachetsaarthi.offline.domain.OfflinePackManifest;
import in.sachetsaarthi.offline.service.OfflineSyncService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.time.Instant;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;

class OfflineSyncServiceTest {

    private OfflineSyncService offlineSyncService;

    @BeforeEach
    void setUp() {
        offlineSyncService = new OfflineSyncService();
    }

    @Test
    @DisplayName("Manifest returns all four foundational emergency packs with SHA-256 hashes")
    void testManifestContainsPacks() {
        OfflinePackManifest manifest = offlineSyncService.getManifest();

        assertThat(manifest.packs()).hasSize(4);
        assertThat(manifest.packs()).anyMatch(p -> p.packId().equals("PACK-FLOOD-V1"));
        assertThat(manifest.packs()).anyMatch(p -> p.packId().equals("PACK-CYCLONE-V1"));
        assertThat(manifest.packs()).anyMatch(p -> p.packId().equals("PACK-EARTHQUAKE-V1"));
        assertThat(manifest.packs()).anyMatch(p -> p.packId().equals("PACK-FIRE-V1"));
        assertThat(manifest.packs()).allMatch(p -> p.sha256Checksum().matches("[0-9a-f]{64}"));
    }

    @Test
    @DisplayName("Flood pack contains multilingual rules and verified emergency helplines")
    void testFloodPackContent() {
        Optional<OfflineEmergencyPack> packOpt = offlineSyncService.getPack("PACK-FLOOD-V1");

        assertThat(packOpt).isPresent();
        OfflineEmergencyPack pack = packOpt.get();
        assertThat(pack.rules()).isNotEmpty();
        assertThat(pack.rules()).allMatch(r -> !r.descriptionEn().isBlank());
        assertThat(pack.rules()).allMatch(r -> !r.descriptionHi().isBlank());
        assertThat(pack.rules()).allMatch(r -> !r.descriptionMai().isBlank());
        assertThat(pack.emergencyContacts()).containsKey("National Emergency");
        assertThat(pack.emergencyContacts().get("National Emergency")).isEqualTo("112");
    }

    @Test
    @DisplayName("Pack verification detects matching checksum and freshness")
    void testVerificationSuccess() {
        OfflineEmergencyPack pack = offlineSyncService.getPack("PACK-FLOOD-V1").orElseThrow();
        OfflineSyncService.PackVerificationStatus status = offlineSyncService.verifyClientPack(
                "PACK-FLOOD-V1",
                pack.sha256Checksum(),
                Instant.parse("2026-01-01T12:00:00Z")
        );

        assertThat(status).isEqualTo(OfflineSyncService.PackVerificationStatus.UP_TO_DATE);
    }

    @Test
    @DisplayName("Pack verification flags checksum mismatch when content is tampered")
    void testTamperedPackDetection() {
        OfflineSyncService.PackVerificationStatus status = offlineSyncService.verifyClientPack(
                "PACK-FLOOD-V1",
                "invalid-sha256-checksum",
                Instant.now()
        );

        assertThat(status).isEqualTo(OfflineSyncService.PackVerificationStatus.CHECKSUM_MISMATCH);
    }

    @Test
    @DisplayName("Pack verification flags stale pack after threshold hours")
    void testStalePackDetection() {
        OfflineEmergencyPack pack = offlineSyncService.getPack("PACK-FLOOD-V1").orElseThrow();
        // 48 hours threshold from 2026-01-01T00:00:00Z; checking 72 hours later
        OfflineSyncService.PackVerificationStatus status = offlineSyncService.verifyClientPack(
                "PACK-FLOOD-V1",
                pack.sha256Checksum(),
                Instant.parse("2026-01-04T01:00:00Z")
        );

        assertThat(status).isEqualTo(OfflineSyncService.PackVerificationStatus.STALE);
    }

    @Test
    @DisplayName("Pack verification returns NOT_FOUND for unknown pack ID")
    void testUnknownPackDetection() {
        OfflineSyncService.PackVerificationStatus status = offlineSyncService.verifyClientPack(
                "PACK-ALIEN-INVASION",
                "abc",
                Instant.now()
        );

        assertThat(status).isEqualTo(OfflineSyncService.PackVerificationStatus.NOT_FOUND);
    }
}
