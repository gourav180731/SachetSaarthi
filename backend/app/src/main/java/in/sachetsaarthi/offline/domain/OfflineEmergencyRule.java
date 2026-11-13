package in.sachetsaarthi.offline.domain;

/**
 * Standard emergency action rule for offline survival packs.
 */
public record OfflineEmergencyRule(
        String actionType, // DO, DO_NOT, PREPARE, SUPPLIES
        String descriptionEn,
        String descriptionHi,
        String descriptionMai
) {
}
