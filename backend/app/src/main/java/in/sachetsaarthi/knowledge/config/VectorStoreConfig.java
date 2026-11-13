package in.sachetsaarthi.knowledge.config;

import in.sachetsaarthi.knowledge.vectorstore.InMemoryVectorStore;
import in.sachetsaarthi.knowledge.vectorstore.VectorStore;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * Wires the {@link VectorStore} implementation.
 *
 * <p>Until pgvector is available, the in-memory store is used. This is clearly marked as
 * NOT for production. When pgvector is installed, add a PgVectorVectorStore implementation
 * and switch this bean.</p>
 */
@Configuration
public class VectorStoreConfig {

    @Bean
    public VectorStore vectorStore(InMemoryVectorStore inMemoryVectorStore) {
        return inMemoryVectorStore;
    }
}
