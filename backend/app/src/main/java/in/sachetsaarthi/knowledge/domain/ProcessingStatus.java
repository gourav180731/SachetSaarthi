package in.sachetsaarthi.knowledge.domain;

/**
 * Processing lifecycle for a knowledge document or version.
 * Independent from {@link ApprovalStatus}.
 */
public enum ProcessingStatus {
    UPLOADED,
    VALIDATING,
    EXTRACTING,
    EXTRACTED,
    CHUNKING,
    CHUNKED,
    EMBEDDING,
    INDEXED,
    FAILED
}
