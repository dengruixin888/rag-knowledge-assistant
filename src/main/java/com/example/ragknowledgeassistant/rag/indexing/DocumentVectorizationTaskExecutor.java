package com.example.ragknowledgeassistant.rag.indexing;

import com.example.ragknowledgeassistant.documentmanagement.model.KnowledgeDocument;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

@Service
public class DocumentVectorizationTaskExecutor {

    private final DocumentVectorizationService documentVectorizationService;

    public DocumentVectorizationTaskExecutor(DocumentVectorizationService documentVectorizationService) {
        this.documentVectorizationService = documentVectorizationService;
    }

    @Async
    public void vectorizeAsync(KnowledgeDocument document, MultipartFile file) {
        documentVectorizationService.vectorize(document, file);
    }

    @Async
    public void vectorizeAsync(KnowledgeDocument document) {
        documentVectorizationService.vectorize(document);
    }
}
