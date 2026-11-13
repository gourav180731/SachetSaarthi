package in.sachetsaarthi.knowledge.domain;

/**
 * Approval lifecycle for a knowledge document or version.
 * Independent from {@link ProcessingStatus}.
 */
public enum ApprovalStatus {
    PENDING_REVIEW,
    APPROVED,
    REJECTED,
    WITHDRAWN,
    EXPIRED
}
