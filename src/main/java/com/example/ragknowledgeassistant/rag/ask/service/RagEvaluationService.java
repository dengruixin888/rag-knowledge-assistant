package com.example.ragknowledgeassistant.rag.ask.service;

import com.example.ragknowledgeassistant.rag.ask.context.ContextBuilder;
import com.example.ragknowledgeassistant.rag.ask.dto.RagChatRequest;
import com.example.ragknowledgeassistant.rag.ask.dto.RagEvaluationItemResponse;
import com.example.ragknowledgeassistant.rag.ask.dto.RagEvaluationQuestion;
import com.example.ragknowledgeassistant.rag.ask.dto.RagEvaluationRequest;
import com.example.ragknowledgeassistant.rag.ask.dto.RagEvaluationResponse;
import com.example.ragknowledgeassistant.rag.ask.dto.RagSourceResponse;
import com.example.ragknowledgeassistant.rag.ask.query.QueryRewriteService;
import com.example.ragknowledgeassistant.rag.ask.retrieval.DocumentRetriever;
import com.example.ragknowledgeassistant.rag.ask.retrieval.RetrievalResult;
import org.springframework.ai.vectorstore.VectorStore;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

@Service
public class RagEvaluationService {

    private final VectorStore vectorStore;
    private final DocumentRetriever documentRetriever;
    private final ContextBuilder contextBuilder;
    private final QueryRewriteService queryRewriteService;

    public RagEvaluationService(
            VectorStore vectorStore,
            DocumentRetriever documentRetriever,
            ContextBuilder contextBuilder,
            QueryRewriteService queryRewriteService
    ) {
        this.vectorStore = vectorStore;
        this.documentRetriever = documentRetriever;
        this.contextBuilder = contextBuilder;
        this.queryRewriteService = queryRewriteService;
    }

    public RagEvaluationResponse evaluate(RagEvaluationRequest request) {
        long totalStart = System.nanoTime();
        List<RagEvaluationItemResponse> items = new ArrayList<>();
        int hitCount = 0;
        int totalRetrieved = 0;
        long itemElapsedTotal = 0;

        for (RagEvaluationQuestion question : request.getQuestions()) {
            long start = System.nanoTime();
            List<RagSourceResponse> sources = new ArrayList<>();
            RagChatRequest chatRequest = toChatRequest(request, question.getQuestion());
            String rewrittenQuestion = queryRewriteService.rewrite(question.getQuestion());
            RetrievalResult retrievalResult = documentRetriever.retrieve(vectorStore, chatRequest, rewrittenQuestion);
            contextBuilder.builder(retrievalResult.documents(), sources);

            boolean hit = isHit(sources, question.getExpectedKeywords());
            if (hit) {
                hitCount++;
            }

            long elapsedMs = (System.nanoTime() - start) / 1_000_000;
            totalRetrieved += sources.size();
            itemElapsedTotal += elapsedMs;

            RagEvaluationItemResponse item = new RagEvaluationItemResponse();
            item.setQuestion(question.getQuestion());
            item.setHit(hit);
            item.setRetrievedCount(sources.size());
            item.setVectorHitCount(retrievalResult.vectorHitCount());
            item.setKeywordHitCount(retrievalResult.keywordHitCount());
            item.setRewrittenQuestion(rewrittenQuestion);
            item.setRetrievalStrategy(retrievalResult.strategy());
            item.setElapsedMs(elapsedMs);
            item.setSources(sources);
            items.add(item);
        }

        RagEvaluationResponse response = new RagEvaluationResponse();
        response.setTotal(items.size());
        response.setHitCount(hitCount);
        response.setHitRate(items.isEmpty() ? 0.0 : hitCount * 1.0 / items.size());
        response.setAverageRetrievedCount(items.isEmpty() ? 0.0 : totalRetrieved * 1.0 / items.size());
        response.setAverageElapsedMs(items.isEmpty() ? 0.0 : itemElapsedTotal * 1.0 / items.size());
        response.setTotalElapsedMs((System.nanoTime() - totalStart) / 1_000_000);
        response.setItems(items);
        return response;
    }

    private RagChatRequest toChatRequest(RagEvaluationRequest request, String question) {
        RagChatRequest chatRequest = new RagChatRequest();
        chatRequest.setQuestion(question);
        chatRequest.setKdId(request.getKdId());
        chatRequest.setFileType(request.getFileType() == null ? "pdf" : request.getFileType());
        chatRequest.setTopK(request.getTopK() == null ? 5 : request.getTopK());
        chatRequest.setSimilarityThreshold(request.getSimilarityThreshold() == null ? 0.7 : request.getSimilarityThreshold());
        chatRequest.setStream(false);
        chatRequest.setEnableQueryRewrite(true);
        return chatRequest;
    }

    private boolean isHit(List<RagSourceResponse> sources, List<String> expectedKeywords) {
        if (expectedKeywords == null || expectedKeywords.isEmpty()) {
            return !sources.isEmpty();
        }
        String merged = sources.stream()
                .map(RagSourceResponse::getContext)
                .reduce("", (left, right) -> left + "\n" + right)
                .toLowerCase(Locale.ROOT);
        return expectedKeywords.stream()
                .filter(keyword -> keyword != null && !keyword.isBlank())
                .map(keyword -> keyword.toLowerCase(Locale.ROOT))
                .allMatch(merged::contains);
    }
}
