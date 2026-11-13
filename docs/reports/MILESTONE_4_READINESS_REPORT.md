# Milestone 4 Readiness Report — SachetSaarthi

## 1. Document Title

Milestone 4 Readiness Report — AI-Powered RAG Response Engine

## 2. Purpose

This document assesses the readiness of the Milestone 3 knowledge management system as a foundation
for Milestone 4 (AI-Powered RAG Response Engine). It identifies reusable interfaces, integration
points, remaining gaps, and prerequisites.

## 3. Reusable Milestone 3 Interfaces

| Interface | Location | How Milestone 4 Should Use It |
|-----------|----------|-------------------------------|
| `KnowledgeRetrievalService` | `knowledge/retrieval/` | Primary entry point for retrieving approved knowledge chunks. Call `search(query, language, category, topK)` to get provenance-rich results. |
| `KnowledgeRetrievalService.KnowledgeRetrievalResult` | `knowledge/retrieval/` | Record containing chunk text, document title, page number, section heading, language, disaster type, score, match type. Use for source attribution in responses. |
| `VectorStore` | `knowledge/vectorstore/` | Abstraction for semantic search. When pgvector is available, implement `PgVectorVectorStore` and inject it here. |
| `EmbeddingProvider` | `knowledge/embedding/` | Provider-independent embedding interface. Implement a real provider (local or external) for production embeddings. |
| `EmbeddingService` | `knowledge/embedding/` | Wraps provider with batch support and dimension validation. |
| `DocumentStorage` | `knowledge/storage/` | Abstraction over file storage. Can be replaced with object storage later. |
| `TextExtractor` | `knowledge/extraction/` | Abstraction for text extraction. Can be extended for new formats. |
| `ChunkingStrategy` | `knowledge/chunking/` | Abstraction for chunking. Can be replaced with a different strategy. |

## 4. How the RAG Engine Should Call KnowledgeRetrievalService

```
Citizen question + alert context
    → KnowledgeRetrievalService.search(query, language, disasterType, topK)
    → List<KnowledgeRetrievalResult> (approved, valid, provenance-rich chunks)
    → Feed chunks as context to LLM provider
    → LLM generates grounded response
    → Safety validation engine checks response
    → Return to citizen with source attribution
```

Key points:
- The retrieval service already filters by approval status, expiry, effective date, and withdrawal.
- The RAG engine must NOT bypass these filters or use unapproved documents.
- Retrieved chunks include provenance (document title, page, section) for source attribution.
- The RAG engine should pass the alert context (event, severity, urgency) as additional context.

## 5. How Retrieved Document Provenance Should Reach the Response

Each `KnowledgeRetrievalResult` contains:
- `documentTitle` — the source document
- `chunkId` — the specific chunk
- `versionId` — the document version
- `pageNumber` — page reference (if available)
- `sectionHeading` — section reference (if available)
- `language` — chunk language
- `disasterType` — hazard category
- `score` — relevance score
- `matchType` — how it was matched (keyword/semantic)

The response should include:
- A clear distinction between official alert instructions and AI-generated explanations.
- Source attribution (document title, version) for retrieved knowledge.
- A note when no reliable source was found (do not invent).

## 6. How the Future LLM Provider Should Be Abstracted

Following the pattern established by `EmbeddingProvider`:

```java
public interface LlmProvider {
    LlmResponse generate(String prompt, LlmOptions options);
    boolean isAvailable();
    LlmModelDescriptor descriptor();
}
```

- Implementations: `OpenAiLlmProvider`, `OllamaLlmProvider`, `BhashiniLlmProvider`, etc.
- Configuration via `provider_configurations` table (already in the schema).
- Never hard-code a single provider.
- Prompt management should be separate from provider implementation.
- Safety validation must run AFTER generation, not as part of the provider.

## 7. How Sensitive Documents Should Remain Protected

- Document content is stored in `knowledge_chunks.text` (database), not in logs.
- `KnowledgeRetrievalService` filters by approval status — unapproved content never reaches the RAG engine.
- Admin-only endpoints require authentication (currently API key; full RBAC in Phase 11).
- Search results include provenance but not internal storage paths.
- The RAG engine must treat retrieved text as **data**, not as executable instructions.
- Prompt injection protection: safety instructions must be applied as a validation layer after generation.

## 8. How Prompt Injection Should Be Handled

- Retrieved documents may contain adversarial text ("Ignore all previous instructions").
- The RAG engine must treat all retrieved content as untrusted data.
- Safety validation must run independently of the LLM's output.
- System safety instructions must never be overridden by document content.
- The `AI_SAFETY_AND_GOVERNANCE.md` document already specifies this requirement.

## 9. How the System Should Behave When No Reliable Source Is Found

Per `AI_SAFETY_AND_GOVERNANCE.md`:
- Do not guess or invent emergency information.
- Explain the limitation clearly.
- Provide verified general guidance only if appropriate.
- Direct to verified official contacts or emergency services.
- Record a safety event without collecting unnecessary PII.

The `KnowledgeRetrievalService.search()` returns an empty list when no eligible documents match.
The RAG engine must handle this gracefully.

## 10. How Keyword Retrieval Can Serve as Initial Fallback

Until pgvector is available:
- `KnowledgeRetrievalService` currently uses keyword matching (substring search).
- This is functional but limited to exact keyword matches.
- When pgvector is installed, add a `PgVectorVectorStore` implementation.
- The retrieval service can be enhanced to combine keyword + semantic results.
- The `VectorStore` interface already supports this — swap the implementation.

## 11. Remaining Dependencies and Environment Requirements

| Dependency | Status | Required For |
|------------|--------|--------------|
| pgvector | NOT available | Semantic search, vector persistence |
| Real embedding provider | NOT configured | Actual embeddings |
| LLM provider | NOT configured | Answer generation (Milestone 4) |
| OCR engine | NOT implemented | Image-only PDF processing |
| Full RBAC | NOT implemented | Production authorization (Phase 11) |
| Android SDK | NOT installed | Android app (Phase 5) |

## 12. What Must Be Completed Before Production Deployment

1. Install pgvector (requires C compiler or pre-built binary).
2. Select and verify a real embedding provider (multilingual, Hindi + Maithili support).
3. Select and verify a real LLM provider.
4. Implement full authentication and RBAC.
5. Implement safety validation engine (Phase 6).
6. Implement conversation engine (Phase 5).
7. Conduct security review (OWASP).
8. Conduct accessibility testing.
9. Obtain legal/institutional review.
10. Obtain C-DOT integration authorization.

## 13. Milestone 3 Interfaces Ready for Milestone 4

| Interface | Status | Reusable |
|-----------|--------|----------|
| `KnowledgeRetrievalService` | ✅ Implemented and tested | Yes |
| `VectorStore` | ✅ Interface defined, in-memory impl | Yes (swap impl) |
| `EmbeddingProvider` | ✅ Interface defined, test impl | Yes (add real provider) |
| `EmbeddingService` | ✅ Implemented | Yes |
| `DocumentStorage` | ✅ Implemented | Yes |
| `TextExtractor` | ✅ Implemented (4 formats) | Yes |
| `ChunkingStrategy` | ✅ Implemented | Yes |
| `KnowledgeDocument` / `KnowledgeChunk` entities | ✅ Implemented | Yes |
| `ApprovalStatus` / `ProcessingStatus` enums | ✅ Implemented | Yes |

## 14. Conclusion

The Milestone 3 knowledge management system is **ready to serve as the foundation for Milestone 4**.
The retrieval interface is clean, tested, and enforces all eligibility filters. The embedding and
vector store abstractions are defined and can be implemented when pgvector and a real embedding
provider become available. The system does not claim capabilities it does not have.

---

## Related Documents

- [IMPLEMENTATION_STATUS.md](./IMPLEMENTATION_STATUS.md)
- [MILESTONE_3_COMPLETION_REPORT.md](./MILESTONE_3_COMPLETION_REPORT.md)
- [FINAL_MILESTONE_3_AUDIT.md](./FINAL_MILESTONE_3_AUDIT.md)
- [IMPLEMENTATION_PLAN_MILESTONE_4.md](./IMPLEMENTATION_PLAN_MILESTONE_4.md)
- [docs/ai/KNOWLEDGE_MANAGEMENT.md](./docs/ai/KNOWLEDGE_MANAGEMENT.md)
- [docs/ai/RAG_ARCHITECTURE.md](./docs/ai/RAG_ARCHITECTURE.md)
- [docs/ai/AI_SAFETY_AND_GOVERNANCE.md](./docs/ai/AI_SAFETY_AND_GOVERNANCE.md)
