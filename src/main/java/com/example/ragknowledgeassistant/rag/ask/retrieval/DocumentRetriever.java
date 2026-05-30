package com.example.ragknowledgeassistant.rag.ask.retrieval;

import com.example.ragknowledgeassistant.rag.ask.dto.RagChatRequest;
import com.example.ragknowledgeassistant.rag.indexing.ChunkTextRepository;
import org.springframework.ai.document.Document;
import org.springframework.ai.vectorstore.SearchRequest;
import org.springframework.ai.vectorstore.VectorStore;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@Component
public class DocumentRetriever {

    private static final String DEFAULT_FILE_TYPE = "pdf";

    private final RuleBasedDocumentReranker documentReranker;
    private final ChunkTextRepository chunkTextRepository;

    public DocumentRetriever(RuleBasedDocumentReranker documentReranker, ChunkTextRepository chunkTextRepository) {
        this.documentReranker = documentReranker;
        this.chunkTextRepository = chunkTextRepository;
    }

    public List<Document> retriever(VectorStore vectorStore, String question, Integer topK, Double similarityThreshold) {
        SearchRequest searchRequest = SearchRequest.builder()
                .query(question)
                .topK(expandedTopK(topK))
                .similarityThreshold(similarityThreshold)
                .filterExpression("file_type == 'pdf'")
                .build();
        List<Document> candidates = markChannel(vectorStore.similaritySearch(searchRequest), "vector");
        return documentReranker.rerank(question, candidates, safeTopK(topK));
    }

    public List<Document> retriever(VectorStore vectorStore, RagChatRequest chatQuestion) {
        return retrieve(vectorStore, chatQuestion, chatQuestion.getQuestion()).documents();
    }

    public RetrievalResult retrieve(VectorStore vectorStore, RagChatRequest chatQuestion, String retrievalQuestion) {
        Long knowledgeBaseId = parseKnowledgeBaseId(chatQuestion.getKdId());
        String fileType = normalizeFileType(chatQuestion.getFileType());
        int finalTopK = safeTopK(chatQuestion.getTopK());
        int expandedTopK = expandedTopK(finalTopK);

        SearchRequest searchRequest = SearchRequest.builder()
                .query(retrievalQuestion)
                .topK(expandedTopK)
                .similarityThreshold(chatQuestion.getSimilarityThreshold())
                .filterExpression(String.format("kb_id == %s and file_type == '%s'", knowledgeBaseId, fileType))
                .build();

        List<Document> vectorCandidates = markChannel(vectorStore.similaritySearch(searchRequest), "vector");
        List<Document> keywordCandidates = chunkTextRepository.search(
                knowledgeBaseId,
                fileType,
                retrievalQuestion,
                expandedTopK
        );

        List<Document> mergedCandidates = mergeCandidates(vectorCandidates, keywordCandidates);
        List<Document> reranked = documentReranker.rerank(retrievalQuestion, mergedCandidates, finalTopK);
        return new RetrievalResult(reranked, vectorCandidates.size(), keywordCandidates.size(), "hybrid_vector_keyword_rule_rerank");
    }

    private List<Document> mergeCandidates(List<Document> vectorCandidates, List<Document> keywordCandidates) {
        Map<String, Document> merged = new LinkedHashMap<>();
        for (Document document : vectorCandidates) {
            document.getMetadata().put("retrieval_channel", "vector");
            merged.put(candidateKey(document), document);
        }
        for (Document document : keywordCandidates) {
            String key = candidateKey(document);
            Document existing = merged.get(key);
            if (existing == null) {
                document.getMetadata().put("retrieval_channel", "keyword");
                merged.put(key, document);
            } else {
                existing.getMetadata().put("retrieval_channel", "hybrid");
                existing.getMetadata().put("keyword_score", document.getMetadata().get("keyword_score"));
            }
        }
        return new ArrayList<>(merged.values());
    }

    private List<Document> markChannel(List<Document> documents, String channel) {
        if (documents == null) {
            return List.of();
        }
        documents.forEach(document -> document.getMetadata().put("retrieval_channel", channel));
        return documents;
    }

    private String candidateKey(Document document) {
        Map<String, Object> metadata = document.getMetadata();
        return metadata.getOrDefault("file_id", "unknown")
                + ":"
                + metadata.getOrDefault("page_number", "unknown")
                + ":"
                + metadata.getOrDefault("chunk_index", "unknown");
    }

    private Long parseKnowledgeBaseId(String kdId) {
        if (kdId == null || !kdId.matches("\\d+")) {
            throw new IllegalArgumentException("知识库 ID 必须是正整数");
        }
        return Long.parseLong(kdId);
    }

    private String normalizeFileType(String fileType) {
        String normalized = fileType == null || fileType.isBlank() ? DEFAULT_FILE_TYPE : fileType.trim().toLowerCase();
        if (!normalized.matches("[a-z0-9_-]{1,20}")) {
            throw new IllegalArgumentException("文件类型参数不合法");
        }
        return normalized;
    }

    private int expandedTopK(Integer topK) {
        int safeTopK = safeTopK(topK);
        return Math.min(Math.max(safeTopK * 4, safeTopK), 32);
    }

    private int safeTopK(Integer topK) {
        return topK == null ? 5 : topK;
    }
}
