-- SachetSaarthi — Milestone 3: Emergency Knowledge Management (V3)
--
-- Adds the knowledge repository: categories, sources, documents, versions, extractions,
-- chunks, approval history, processing jobs.
--
-- NOTE: pgvector is NOT available on this PostgreSQL installation (no vector.control).
-- Vector storage columns are therefore NOT created in this migration. When pgvector becomes
-- available, a future migration (V4) will add a vector column and the embedding metadata
-- already captured in knowledge_chunks (model identity, dimensions) will support re-embedding.
--
-- All tables use UUID primary keys consistent with existing schema conventions.

-- --- Categories ---
CREATE TABLE knowledge_categories (
    id            UUID PRIMARY KEY,
    name          VARCHAR(128) NOT NULL UNIQUE,
    description   VARCHAR(1024),
    parent_id     UUID,
    disaster_type VARCHAR(64),
    language      VARCHAR(16),
    active        BOOLEAN NOT NULL DEFAULT TRUE,
    created_at    TIMESTAMPTZ NOT NULL,
    updated_at    TIMESTAMPTZ NOT NULL,
    CONSTRAINT fk_knowledge_categories_parent FOREIGN KEY (parent_id)
        REFERENCES knowledge_categories(id) ON DELETE SET NULL
);

CREATE INDEX idx_knowledge_categories_name ON knowledge_categories (name);
CREATE INDEX idx_knowledge_categories_disaster_type ON knowledge_categories (disaster_type);

-- --- Sources ---
CREATE TABLE knowledge_sources (
    id            UUID PRIMARY KEY,
    name          VARCHAR(255) NOT NULL,
    organization  VARCHAR(255),
    reference     VARCHAR(1024),
    url           VARCHAR(2048),
    verified      BOOLEAN NOT NULL DEFAULT FALSE,
    created_at    TIMESTAMPTZ NOT NULL,
    updated_at    TIMESTAMPTZ NOT NULL
);

CREATE INDEX idx_knowledge_sources_name ON knowledge_sources (name);

-- --- Documents ---
CREATE TABLE knowledge_documents (
    id                UUID PRIMARY KEY,
    title             VARCHAR(512) NOT NULL,
    description       TEXT,
    original_filename VARCHAR(512) NOT NULL,
    storage_identifier VARCHAR(512) NOT NULL,
    content_type      VARCHAR(128) NOT NULL,
    file_size         BIGINT NOT NULL,
    checksum_sha256   VARCHAR(64) NOT NULL,
    source_id         UUID,
    category_id       UUID,
    disaster_type     VARCHAR(64),
    language          VARCHAR(16) NOT NULL,
    publication_date  TIMESTAMPTZ,
    effective_date    TIMESTAMPTZ,
    review_date       TIMESTAMPTZ,
    expiry_date       TIMESTAMPTZ,
    processing_status VARCHAR(32) NOT NULL,
    approval_status   VARCHAR(32) NOT NULL,
    current_version   INTEGER,
    withdrawn_at      TIMESTAMPTZ,
    withdrawal_reason VARCHAR(1024),
    uploaded_by       VARCHAR(255) NOT NULL,
    uploaded_at       TIMESTAMPTZ NOT NULL,
    updated_at        TIMESTAMPTZ NOT NULL,
    CONSTRAINT fk_knowledge_documents_source FOREIGN KEY (source_id)
        REFERENCES knowledge_sources(id) ON DELETE SET NULL,
    CONSTRAINT fk_knowledge_documents_category FOREIGN KEY (category_id)
        REFERENCES knowledge_categories(id) ON DELETE SET NULL,
    CONSTRAINT uq_knowledge_documents_checksum UNIQUE (checksum_sha256)
);

CREATE INDEX idx_knowledge_documents_approval ON knowledge_documents (approval_status);
CREATE INDEX idx_knowledge_documents_processing ON knowledge_documents (processing_status);
CREATE INDEX idx_knowledge_documents_language ON knowledge_documents (language);
CREATE INDEX idx_knowledge_documents_category ON knowledge_documents (category_id);
CREATE INDEX idx_knowledge_documents_disaster_type ON knowledge_documents (disaster_type);
CREATE INDEX idx_knowledge_documents_expiry ON knowledge_documents (expiry_date);

-- --- Document versions ---
CREATE TABLE knowledge_document_versions (
    id                UUID PRIMARY KEY,
    document_id       UUID NOT NULL,
    version_number    INTEGER NOT NULL,
    original_filename VARCHAR(512) NOT NULL,
    storage_identifier VARCHAR(512) NOT NULL,
    content_type      VARCHAR(128) NOT NULL,
    file_size         BIGINT NOT NULL,
    checksum_sha256   VARCHAR(64) NOT NULL,
    processing_status VARCHAR(32) NOT NULL,
    approval_status   VARCHAR(32) NOT NULL,
    approved_by       VARCHAR(255),
    approved_at       TIMESTAMPTZ,
    rejection_reason  TEXT,
    is_current        BOOLEAN NOT NULL DEFAULT FALSE,
    created_at        TIMESTAMPTZ NOT NULL,
    updated_at        TIMESTAMPTZ NOT NULL,
    CONSTRAINT fk_knowledge_versions_document FOREIGN KEY (document_id)
        REFERENCES knowledge_documents(id) ON DELETE CASCADE,
    CONSTRAINT uq_knowledge_versions_document_version UNIQUE (document_id, version_number)
);

CREATE INDEX idx_knowledge_versions_document ON knowledge_document_versions (document_id);
CREATE INDEX idx_knowledge_versions_approval ON knowledge_document_versions (approval_status);

-- --- Extractions ---
CREATE TABLE knowledge_extractions (
    id              UUID PRIMARY KEY,
    version_id      UUID NOT NULL,
    engine          VARCHAR(128) NOT NULL,
    status          VARCHAR(32) NOT NULL,
    extracted_text  TEXT,
    normalized_text TEXT,
    page_count      INTEGER,
    text_checksum   VARCHAR(64),
    error_message   TEXT,
    extracted_at    TIMESTAMPTZ NOT NULL,
    CONSTRAINT fk_knowledge_extractions_version FOREIGN KEY (version_id)
        REFERENCES knowledge_document_versions(id) ON DELETE CASCADE
);

CREATE INDEX idx_knowledge_extractions_version ON knowledge_extractions (version_id);

-- --- Chunks ---
CREATE TABLE knowledge_chunks (
    id                UUID PRIMARY KEY,
    document_id       UUID NOT NULL,
    version_id        UUID NOT NULL,
    chunk_index       INTEGER NOT NULL,
    text              TEXT NOT NULL,
    normalized_text   TEXT,
    page_number       INTEGER,
    section_heading   VARCHAR(512),
    language          VARCHAR(16) NOT NULL,
    category          VARCHAR(128),
    token_estimate    INTEGER,
    checksum          VARCHAR(64) NOT NULL,
    created_at        TIMESTAMPTZ NOT NULL,
    CONSTRAINT fk_knowledge_chunks_document FOREIGN KEY (document_id)
        REFERENCES knowledge_documents(id) ON DELETE CASCADE,
    CONSTRAINT fk_knowledge_chunks_version FOREIGN KEY (version_id)
        REFERENCES knowledge_document_versions(id) ON DELETE CASCADE,
    CONSTRAINT uq_knowledge_chunks_version_index UNIQUE (version_id, chunk_index)
);

CREATE INDEX idx_knowledge_chunks_document ON knowledge_chunks (document_id);
CREATE INDEX idx_knowledge_chunks_version ON knowledge_chunks (version_id);
CREATE INDEX idx_knowledge_chunks_language ON knowledge_chunks (language);

-- --- Approval history ---
CREATE TABLE knowledge_approval_history (
    id              UUID PRIMARY KEY,
    document_id     UUID NOT NULL,
    version_id      UUID NOT NULL,
    action          VARCHAR(32) NOT NULL,
    actor           VARCHAR(255) NOT NULL,
    reason          TEXT,
    created_at      TIMESTAMPTZ NOT NULL,
    CONSTRAINT fk_knowledge_approval_document FOREIGN KEY (document_id)
        REFERENCES knowledge_documents(id) ON DELETE CASCADE,
    CONSTRAINT fk_knowledge_approval_version FOREIGN KEY (version_id)
        REFERENCES knowledge_document_versions(id) ON DELETE CASCADE
);

CREATE INDEX idx_knowledge_approval_document ON knowledge_approval_history (document_id);
CREATE INDEX idx_knowledge_approval_created_at ON knowledge_approval_history (created_at);

-- --- Processing jobs ---
CREATE TABLE knowledge_processing_jobs (
    id              UUID PRIMARY KEY,
    document_id     UUID NOT NULL,
    version_id      UUID NOT NULL,
    job_type        VARCHAR(32) NOT NULL,
    status          VARCHAR(32) NOT NULL,
    attempt_count   INTEGER NOT NULL DEFAULT 0,
    max_attempts    INTEGER NOT NULL DEFAULT 3,
    error_message   TEXT,
    started_at      TIMESTAMPTZ,
    completed_at    TIMESTAMPTZ,
    created_at      TIMESTAMPTZ NOT NULL,
    updated_at      TIMESTAMPTZ NOT NULL,
    CONSTRAINT fk_knowledge_jobs_document FOREIGN KEY (document_id)
        REFERENCES knowledge_documents(id) ON DELETE CASCADE,
    CONSTRAINT fk_knowledge_jobs_version FOREIGN KEY (version_id)
        REFERENCES knowledge_document_versions(id) ON DELETE CASCADE
);

CREATE INDEX idx_knowledge_jobs_status ON knowledge_processing_jobs (status);
CREATE INDEX idx_knowledge_jobs_document ON knowledge_processing_jobs (document_id);
