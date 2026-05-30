package com.example.ragknowledgeassistant.rag.Splitter;

import org.springframework.ai.document.Document;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
public class CustomSplitter implements Splitter {

    @Override
    public List<Document> documentSplitter(List<Document> documents, int chunkSize, int overlap) {
        return splitter(documents, chunkSize, overlap);
    }

    public List<Document> DocumentSplitter(List<Document> documents, int chunkSize, int overlap) {
        return documentSplitter(documents, chunkSize, overlap);
    }

    public List<Document> splitter(List<Document> documents, int chunkSize, int overlap) {
        if (chunkSize <= 0) {
            throw new IllegalArgumentException("chunkSize must be greater than 0");
        }
        if (overlap < 0) {
            throw new IllegalArgumentException("overlap must be greater than or equal to 0");
        }
        if (overlap >= chunkSize) {
            throw new IllegalArgumentException("overlap must be less than chunkSize");
        }

        List<Document> documentList = new ArrayList<>();
        for (Document document : documents) {
            String text = document.getText();
            if (text == null || text.isEmpty()) {
                continue;
            }

            int start = 0;
            int chunkIndex = 0;
            while (start < text.length()) {
                int end = Math.min(start + chunkSize, text.length());
                String chunk = text.substring(start, end);
                Map<String, Object> metadata = new HashMap<>(document.getMetadata());
                metadata.put("chunk_index", chunkIndex);

                documentList.add(new Document(chunk, metadata));

                if (end == text.length()) {
                    break;
                }
                start = end - overlap;
                chunkIndex++;
            }
        }
        return documentList;
    }
}
