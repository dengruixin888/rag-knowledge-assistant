package com.example.ragknowledgeassistant.rag.indexing;

import org.springframework.ai.document.Document;

import java.util.List;

public interface ChunkTextRepository {

    void deleteByDocumentId(Long documentId);

    void saveAll(Long knowledgeBaseId, Long documentId, List<Document> chunks);

    List<Document> search(Long knowledgeBaseId, String fileType, String query, int limit);
}
