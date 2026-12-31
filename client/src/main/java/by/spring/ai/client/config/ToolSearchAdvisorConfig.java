package by.spring.ai.client.config;

import org.springframework.ai.embedding.EmbeddingModel;
import org.springframework.ai.vectorstore.SimpleVectorStore;
import org.springframework.ai.vectorstore.VectorStore;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class ToolSearchAdvisorConfig {

  /**
   * In-memory vector store with no persistence: the tool-search index is rebuilt from scratch on every restart. Acceptable for a demo, but
   * a persistent store would be needed to survive restarts in a real deployment.
   */
  @Bean
  VectorStore vectorStore(EmbeddingModel embeddingModel) {
    return SimpleVectorStore.builder(embeddingModel)
        .build();
  }
}
