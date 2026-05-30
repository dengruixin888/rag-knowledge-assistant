package com.example.ragknowledgeassistant.rag.Cleaner;

import org.springframework.ai.document.Document;

import java.util.List;

public interface Cleaner {
    List<Document> cleaner(List<Document> documents);

}
