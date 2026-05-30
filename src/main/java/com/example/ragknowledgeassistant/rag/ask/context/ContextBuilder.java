package com.example.ragknowledgeassistant.rag.ask.context;

import com.example.ragknowledgeassistant.rag.ask.dto.RagSourceResponse;
import org.springframework.ai.document.Document;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
public class ContextBuilder {

    public String builder(List<Document> documents, List<RagSourceResponse> sourceList) {
        StringBuilder context = new StringBuilder();

        for (int i = 0; i < documents.size(); i++) {
            Document document = documents.get(i);
            String documentText = document.getText();
            String fileName = metadataValue(document, "file_name");
            String documentId = metadataValue(document, "file_id");
            String pageNumber = metadataValue(document, "page_number");
            String chunkIndex = metadataValue(document, "chunk_index");
            String rerankScore = metadataValue(document, "rerank_score");
            String retrievalChannel = metadataValue(document, "retrieval_channel");

            context.append("[").append(i).append("]\n")
                    .append(documentText).append("\n")
                    .append("来源文件：").append(fileName).append("\n")
                    .append("文件ID：").append(documentId).append("\n")
                    .append("页码：").append(pageNumber).append("\n")
                    .append("切块索引：").append(chunkIndex).append("\n\n");

            RagSourceResponse source = new RagSourceResponse();
            source.setContext(documentText);
            source.setFileName(fileName);
            source.setPageNumber(pageNumber);
            source.setChunkIndex(chunkIndex);
            source.setSerialNumber(i);
            source.setRerankScore(parseDouble(rerankScore));
            source.setRetrievalChannel(retrievalChannel);
            sourceList.add(source);
        }

        return context.toString();
    }

    private String metadataValue(Document document, String key) {
        Object value = document.getMetadata().get(key);
        return value == null ? "unknown" : value.toString();
    }

    private Double parseDouble(String value) {
        try {
            return Double.parseDouble(value);
        } catch (NumberFormatException exception) {
            return null;
        }
    }
}
