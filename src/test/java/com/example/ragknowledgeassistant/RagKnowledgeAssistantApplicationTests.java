package com.example.ragknowledgeassistant;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.Disabled;
import org.springframework.boot.test.context.SpringBootTest;

@SpringBootTest
@Disabled("Manual smoke test: requires local PostgreSQL, pgvector schema initialization, and model configuration.")
class RagKnowledgeAssistantApplicationTests {

    @Test
    void contextLoads() {
    }

}
