# Implementation Plan — Milestone 3

## 1. Document Title

Implementation Plan — Milestone 3: Emergency Knowledge Management System

## 2. Purpose

Plan the third milestone: a complete, functional Emergency Knowledge Management System that becomes the
trusted information foundation for SachetSaarthi's future AI/RAG engine (Milestone 4).

## 3. Environment Verification (actual)

| Component | Status |
|-----------|--------|
| PostgreSQL | 18.6, running, sachetsaarthi db |
| PostGIS | 3.6.2, enabled |
| pgvector | **NOT AVAILABLE** — no vector.control, no vector.dll, no C compiler, no package manager support |
| Java | 22.0.2 (target 25) |
| Maven | 3.9.9 |

### pgvector blocker (honestly documented)

pgvector cannot be built or installed on this environment:
- No pre-built Windows binary available (no releases on GitHub, no package manager support).
- No C compiler (gcc, cl, mingw) available to build from source.
- Stack Builder requires manual GUI interaction and administrator elevation.
- The `sachetsaarthi` database has PostGIS only.

**Decision:** Implement the full knowledge management system (upload, validation, extraction, chunking,
approval, versioning, retrieval) WITHOUT pgvector. Define a clean `VectorStore` interface that can be
implemented with pgvector when available. Provide an in-memory vector store for testing (clearly marked
as NOT for production). Vector operations will be classified as **C. Blocked by environment** in the
completion report.

## 4. Scope

### In scope (Milestone 3)
- Knowledge module: document upload, validation, storage, metadata, extraction, chunking, approval, versioning, retrieval
- Flyway V3 migration: knowledge tables (no vector columns — those come when pgvector is available)
- PDF/TXT/DOCX/Markdown text extraction
- Sentence-aware chunking with page references
- Embedding provider abstraction (interface + test provider)
- In-memory vector store for testing
- Approval workflow (pending → approved/rejected/withdrawn/expired)
- Document versioning
- Knowledge retrieval with eligibility filters
- Admin REST APIs
- Comprehensive tests
- Documentation

### Out of scope (Milestone 4+)
- LLM conversational responses
- AI chatbot / RAG answer generation
- Voice interaction
- Android application
- Offline sync

## 5. Architecture

New package: `in.sachetsaarthi.knowledge.*`

Sub-packages:
- `domain` — entities, enums
- `dto` — request/response records
- `repository` — Spring Data JPA repos
- `service` — business logic
- `storage` — document storage abstraction
- `extraction` — text extraction (PDF, DOCX, TXT, MD)
- `chunking` — document chunking
- `embedding` — embedding provider abstraction
- `vectorstore` — VectorStore interface + in-memory implementation
- `retrieval` — knowledge retrieval service
- `api` — REST controllers
- `validation` — file validation

## 6. Database Design (Flyway V3)

Tables:
- `knowledge_categories` — category definitions
- `knowledge_sources` — source identity
- `knowledge_documents` — document metadata
- `knowledge_document_versions` — version tracking
- `knowledge_extractions` — extraction metadata
- `knowledge_chunks` — chunked text with provenance
- `knowledge_approval_history` — audit trail for approval decisions
- `knowledge_processing_jobs` — background processing status

No vector column (pgvector unavailable). Vector storage deferred to when pgvector is installed.

## 7. Dependencies to Add

- Apache PDFBox (PDF text extraction) — `org.apache.pdfbox:pdfbox`
- Apache POI (DOCX extraction) — `org.apache.poi:poi-ooxml`
- (No pgvector — blocked)

## 8. Files to Create

### Main (knowledge module)
- domain: KnowledgeCategory, KnowledgeDocument, KnowledgeDocumentVersion, KnowledgeSource, KnowledgeExtraction, KnowledgeChunk, KnowledgeApprovalHistory, KnowledgeProcessingJob, enums
- dto: DocumentUploadRequest, DocumentResponse, DocumentStatusResponse, ChunkResponse, SearchRequest, SearchResultResponse, ApprovalRequest, CategoryRequest, CategoryResponse
- repository: KnowledgeDocumentRepository, KnowledgeDocumentVersionRepository, KnowledgeChunkRepository, KnowledgeCategoryRepository, KnowledgeSourceRepository, KnowledgeExtractionRepository, KnowledgeApprovalHistoryRepository, KnowledgeProcessingJobRepository
- service: KnowledgeDocumentService, DocumentProcessingService, TextExtractionService, ChunkingService, KnowledgeApprovalService, KnowledgeVersionService, KnowledgeRetrievalService, KnowledgeCategoryService
- storage: DocumentStorage (interface), LocalDocumentStorage
- extraction: PdfTextExtractor, DocxTextExtractor, PlainTextExtractor, MarkdownExtractor, TextExtractor (interface)
- chunking: ChunkingStrategy (interface), SentenceAwareChunker
- embedding: EmbeddingProvider (interface), EmbeddingModelDescriptor, EmbeddingResult, EmbeddingService
- vectorstore: VectorStore (interface), InMemoryVectorStore
- retrieval: DefaultKnowledgeRetrievalService
- api: KnowledgeController, KnowledgeCategoryController
- validation: FileValidator

### Tests
- KnowledgeDocumentServiceTest (unit)
- TextExtractionTest (unit)
- ChunkingServiceTest (unit)
- KnowledgeApprovalServiceTest (unit)
- KnowledgeRetrievalServiceTest (unit)
- KnowledgeApiIntegrationTest (integration, H2)

### Migration
- V3__knowledge_management.sql

### Docs
- IMPLEMENTATION_PLAN_MILESTONE_3.md (this file)
- MILESTONE_3_COMPLETION_REPORT.md
- Update IMPLEMENTATION_STATUS.md, DATABASE_DESIGN.md, API_DOCUMENTATION.md, etc.

## 9. Acceptance Criteria

1. Existing Milestone 1 and 2 functionality still works.
2. Secure document upload works (PDF, DOCX, TXT, MD).
3. File validation (extension, MIME, size, path traversal) works.
4. Original documents preserved in storage.
5. Metadata stored correctly.
6. PDF text extraction works (multi-page).
7. DOCX extraction works.
8. TXT and Markdown extraction work.
9. Extraction errors handled.
10. Text normalization preserves original.
11. Chunking works with overlap and page references.
12. Embedding provider architecture exists (interface + test provider).
13. Approval workflow works (pending → approved/rejected/withdrawn/expired).
14. Document versioning works.
15. Expired/withdrawn documents excluded from trusted retrieval.
16. Search and retrieval work with provenance.
17. Unauthorized access prevented.
18. Processing failures reported.
19. Automated tests pass.
20. Existing regression tests pass.
21. Database migrations execute.
22. Documentation synchronized.
23. pgvector blocker honestly documented.

## 10. Risks

| Risk | Mitigation |
|------|------------|
| pgvector unavailable | Clean VectorStore interface; in-memory store for tests; document blocker |
| PDFBox/POI library compatibility | Verify versions against Maven Central |
| File storage security | Path traversal prevention, filename sanitization, content-type validation |
| Large file processing | Configurable size limits, bounded chunking |
| H2 vs PostgreSQL divergence | Integration tests use real PostgreSQL where possible |

## 11. Related Documents

- [IMPLEMENTATION_STATUS.md](./IMPLEMENTATION_STATUS.md)
- [MILESTONE_2_COMPLETION_REPORT.md](./MILESTONE_2_COMPLETION_REPORT.md)
- [docs/backend/DATABASE_DESIGN.md](./docs/backend/DATABASE_DESIGN.md)
- [docs/ai/KNOWLEDGE_MANAGEMENT.md](./docs/ai/KNOWLEDGE_MANAGEMENT.md)
- [docs/ai/RAG_ARCHITECTURE.md](./docs/ai/RAG_ARCHITECTURE.md)
