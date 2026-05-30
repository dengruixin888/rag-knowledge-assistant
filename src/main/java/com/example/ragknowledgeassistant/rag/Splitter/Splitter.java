package com.example.ragknowledgeassistant.rag.Splitter;

import org.springframework.ai.document.Document;

import java.util.List;

public interface Splitter {

    List<Document> documentSplitter(List<Document> documents,int chunkSize,int overlap);
}
