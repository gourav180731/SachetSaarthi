package in.sachetsaarthi.alerts.service;

import in.sachetsaarthi.alerts.domain.Alert;

/**
 * Result of normalization: the source-agnostic alert plus a flag indicating whether an
 * existing alert with the same (sender, identifier) was already present (duplicate/replay).
 */
public record NormalizationResult(Alert alert, boolean duplicate) {
}
