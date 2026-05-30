package com.example.ragknowledgeassistant.rag.Store;

import org.springframework.ai.document.Document;
import org.springframework.ai.vectorstore.VectorStore;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.retry.annotation.Backoff;
import org.springframework.retry.annotation.Recover;
import org.springframework.retry.annotation.Retryable;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClientException;

import java.util.List;

@Component
public class PgVectorWriter {

    @Autowired
    private VectorStore vectorStore;

    @Retryable(
            retryFor = { RestClientException.class, RuntimeException.class },
            maxAttempts = 3,
            backoff = @Backoff(delay = 1000, multiplier = 2.0)
    )
    public void writeBatch(List<Document> batch) {
        vectorStore.add(batch);
    }

    @Recover
    public void recover(Exception e, List<Document> batch) {
        throw new RuntimeException("批次写入失败, size=" + batch.size(), e);
    }
}
