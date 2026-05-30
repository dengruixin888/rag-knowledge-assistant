package com.example.ragknowledgeassistant.rag.ask.retrieval;

import org.springframework.ai.document.Document;

import java.util.List;

public record RetrievalResult(
        List<Document> documents,
        int vectorHitCount,
        int keywordHitCount,
        String strategy
) {
}
