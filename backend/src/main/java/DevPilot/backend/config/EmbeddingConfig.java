package DevPilot.backend.config;

import org.springframework.ai.embedding.EmbeddingModel;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Primary;

@Configuration
public class EmbeddingConfig {

    @Bean
    @Primary
    EmbeddingModel primaryEmbeddingModel(
            @Qualifier("googleGenAiTextEmbedding") EmbeddingModel gemini) {
        return gemini;
    }
}