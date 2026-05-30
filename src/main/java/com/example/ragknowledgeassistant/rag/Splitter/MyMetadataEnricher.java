package com.example.ragknowledgeassistant.rag.Splitter;

import org.springframework.ai.chat.model.ChatModel;
import org.springframework.ai.document.Document;
import org.springframework.ai.model.transformer.KeywordMetadataEnricher;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
public class MyMetadataEnricher {
    private ChatModel openAiChatModel;
    public MyMetadataEnricher(ChatModel openAiChatModel){
        this.openAiChatModel = openAiChatModel;
    }
    public List<Document> metadataEnricher(List<Document> documents){
        KeywordMetadataEnricher keywordMetadataEnricher = KeywordMetadataEnricher.builder(openAiChatModel)
                .keywordCount(5)
                .build();
        return keywordMetadataEnricher.apply(documents);
    }
}
