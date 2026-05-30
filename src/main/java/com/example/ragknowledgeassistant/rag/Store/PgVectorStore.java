package com.example.ragknowledgeassistant.rag.Store;

import jakarta.annotation.Resource;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.ai.document.Document;
import org.springframework.ai.vectorstore.SearchRequest;
import org.springframework.ai.vectorstore.VectorStore;
import org.springframework.stereotype.Service;

import java.util.Collections;
import java.util.List;

@Service
public class PgVectorStore implements RagVectorStore {

    private static final Logger log = LoggerFactory.getLogger(PgVectorStore.class);
    private static final int BATCH_SIZE = 32;

    @Resource
    private VectorStore vectorStore;

    @Resource
    private PgVectorWriter pgVectorWriter;

    @Override
    public void add(List<Document> documents) {
        if (documents == null || documents.isEmpty()) {
            log.warn("Skip vector write because document list is empty.");
            return;
        }

        int total = documents.size();
        int batchCount = (total + BATCH_SIZE - 1) / BATCH_SIZE;
        long start = System.nanoTime();
        int success = 0;
        int failed = 0;

        log.info("Start vector store write: total={}, batchSize={}, batches={}", total, BATCH_SIZE, batchCount);

        for (int i = 0; i < total; i += BATCH_SIZE) {
            int end = Math.min(i + BATCH_SIZE, total);
            List<Document> batch = documents.subList(i, end);
            long batchStart = System.nanoTime();
            try {
                pgVectorWriter.writeBatch(batch);
                success += batch.size();
                log.info("Vector batch {}/{} completed, size={}, elapsedMs={}",
                        (i / BATCH_SIZE) + 1, batchCount, batch.size(),
                        (System.nanoTime() - batchStart) / 1_000_000);
            } catch (Exception exception) {
                failed += batch.size();
                log.error("Vector batch {}/{} failed, size={}",
                        (i / BATCH_SIZE) + 1, batchCount, batch.size(), exception);
            }
        }

        log.info("Vector store write completed: total={}, success={}, failed={}, elapsedMs={}",
                total, success, failed, (System.nanoTime() - start) / 1_000_000);
        if (failed > 0) {
            throw new IllegalStateException("Vector store write failed for " + failed + " chunks");
        }
    }

    @Override
    public void deleteByIds(List<String> ids) {
        if (ids == null || ids.isEmpty()) {
            return;
        }
        log.info("Delete vectors by ids: count={}", ids.size());
        vectorStore.delete(ids);
    }

    @Override
    public void deleteByFilter(String filterExpression) {
        log.info("Delete vectors by filter: {}", filterExpression);
        vectorStore.delete(filterExpression);
    }

    @Override
    public List<Document> search(String query, int topK) {
        return search(query, topK, 0.0, null);
    }

    @Override
    public List<Document> search(String query, int topK, double threshold, String filterExpression) {
        long start = System.nanoTime();
        SearchRequest.Builder builder = SearchRequest.builder()
                .query(query)
                .topK(topK)
                .similarityThreshold(threshold);
        if (filterExpression != null && !filterExpression.isBlank()) {
            builder.filterExpression(filterExpression);
        }

        List<Document> results = vectorStore.similaritySearch(builder.build());
        if (results == null) {
            results = Collections.emptyList();
        }

        log.info("Vector search completed: query='{}', topK={}, threshold={}, filter={}, hit={}, elapsedMs={}",
                query, topK, threshold, filterExpression,
                results.size(), (System.nanoTime() - start) / 1_000_000);
        return results;
    }
}
