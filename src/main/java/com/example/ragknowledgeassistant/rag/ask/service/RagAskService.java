package com.example.ragknowledgeassistant.rag.ask.service;

import com.example.ragknowledgeassistant.rag.ask.citation.CitationExtractor;
import com.example.ragknowledgeassistant.rag.ask.context.ContextBuilder;
import com.example.ragknowledgeassistant.rag.ask.dto.ChatResponse;
import com.example.ragknowledgeassistant.rag.ask.dto.RagChatRequest;
import com.example.ragknowledgeassistant.rag.ask.dto.RagSourceResponse;
import com.example.ragknowledgeassistant.rag.ask.prompt.RagAnswerer;
import com.example.ragknowledgeassistant.rag.ask.query.QueryRewriteService;
import com.example.ragknowledgeassistant.rag.ask.retrieval.DocumentRetriever;
import com.example.ragknowledgeassistant.rag.ask.retrieval.RetrievalResult;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.vectorstore.VectorStore;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Flux;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@Service
public class RagAskService {

    private final VectorStore vectorStore;
    private final ChatClient chatClient;
    private final RagAnswerer ragAnswerer;
    private final ContextBuilder contextBuilder;
    private final DocumentRetriever documentRetriever;
    private final CitationExtractor citationExtractor;
    private final QueryRewriteService queryRewriteService;

    public RagAskService(
            VectorStore vectorStore,
            ChatClient.Builder builder,
            RagAnswerer ragAnswerer,
            ContextBuilder contextBuilder,
            DocumentRetriever documentRetriever,
            CitationExtractor citationExtractor,
            QueryRewriteService queryRewriteService
    ) {
        this.vectorStore = vectorStore;
        this.chatClient = builder.build();
        this.ragAnswerer = ragAnswerer;
        this.contextBuilder = contextBuilder;
        this.documentRetriever = documentRetriever;
        this.citationExtractor = citationExtractor;
        this.queryRewriteService = queryRewriteService;
    }

    public ChatResponse chat(RagChatRequest ragChatRequest) {
        List<RagSourceResponse> sourceList = new ArrayList<>();
        ragChatRequest.setConversationId(UUID.randomUUID().toString());

        String originalQuestion = ragChatRequest.getQuestion();
        String retrievalQuestion = rewriteIfEnabled(ragChatRequest);
        RetrievalResult retrievalResult = documentRetriever.retrieve(vectorStore, ragChatRequest, retrievalQuestion);
        String context = contextBuilder.builder(retrievalResult.documents(), sourceList);

        String answer = ragAnswerer.builder(chatClient, context, originalQuestion);
        List<Integer> invalidCitationNumbers = citationExtractor.markCited(answer, sourceList);

        ChatResponse chatResponse = new ChatResponse();
        chatResponse.setMessage(answer);
        chatResponse.setSourceList(sourceList);
        chatResponse.setOriginalQuestion(originalQuestion);
        chatResponse.setRewrittenQuestion(retrievalQuestion);
        chatResponse.setRetrievalStrategy(retrievalResult.strategy());
        chatResponse.setVectorHitCount(retrievalResult.vectorHitCount());
        chatResponse.setKeywordHitCount(retrievalResult.keywordHitCount());
        chatResponse.setCitedSourceCount((int) citationExtractor.citedCount(sourceList));
        chatResponse.setInvalidCitationNumbers(invalidCitationNumbers);
        return chatResponse;
    }

    public Flux<String> streamChat(RagChatRequest ragChatRequest) {
        List<RagSourceResponse> sourceList = new ArrayList<>();
        ragChatRequest.setConversationId(UUID.randomUUID().toString());

        String originalQuestion = ragChatRequest.getQuestion();
        String retrievalQuestion = rewriteIfEnabled(ragChatRequest);
        RetrievalResult retrievalResult = documentRetriever.retrieve(vectorStore, ragChatRequest, retrievalQuestion);
        String context = contextBuilder.builder(retrievalResult.documents(), sourceList);
        StringBuilder answerBuilder = new StringBuilder();

        return ragAnswerer.stream(chatClient, context, originalQuestion)
                .doOnNext(answerBuilder::append)
                .concatWith(Flux.defer(() -> {
                    List<Integer> invalidCitationNumbers = citationExtractor.markCited(answerBuilder.toString(), sourceList);
                    return Flux.just(formatSourcesEvent(sourceList, retrievalResult, retrievalQuestion, invalidCitationNumbers));
                }));
    }

    private String rewriteIfEnabled(RagChatRequest ragChatRequest) {
        if (Boolean.FALSE.equals(ragChatRequest.getEnableQueryRewrite())) {
            return ragChatRequest.getQuestion();
        }
        return queryRewriteService.rewrite(ragChatRequest.getQuestion());
    }

    private String formatSourcesEvent(
            List<RagSourceResponse> sourceList,
            RetrievalResult retrievalResult,
            String rewrittenQuestion,
            List<Integer> invalidCitationNumbers
    ) {
        StringBuilder builder = new StringBuilder("\n\n---\n参考来源：\n");
        builder.append("检索策略：").append(retrievalResult.strategy()).append("\n")
                .append("改写问题：").append(rewrittenQuestion).append("\n")
                .append("向量召回：").append(retrievalResult.vectorHitCount()).append("\n")
                .append("关键词召回：").append(retrievalResult.keywordHitCount()).append("\n");
        if (!invalidCitationNumbers.isEmpty()) {
            builder.append("无效引用编号：").append(invalidCitationNumbers).append("\n");
        }
        for (RagSourceResponse source : sourceList) {
            builder.append("[")
                    .append(source.getSerialNumber())
                    .append("] ")
                    .append(source.getFileName())
                    .append(" 第")
                    .append(source.getPageNumber())
                    .append("页 chunk=")
                    .append(source.getChunkIndex())
                    .append(" channel=")
                    .append(source.getRetrievalChannel())
                    .append(Boolean.TRUE.equals(source.getCited()) ? " cited" : " related")
                    .append("\n");
        }
        return builder.toString();
    }
}
