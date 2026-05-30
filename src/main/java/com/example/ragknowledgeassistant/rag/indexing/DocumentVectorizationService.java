package com.example.ragknowledgeassistant.rag.indexing;

import com.example.ragknowledgeassistant.documentmanagement.model.DocumentStatus;
import com.example.ragknowledgeassistant.documentmanagement.model.KnowledgeDocument;
import com.example.ragknowledgeassistant.documentmanagement.repository.KnowledgeDocumentRepository;
import com.example.ragknowledgeassistant.rag.Cleaner.Cleaner;
import com.example.ragknowledgeassistant.rag.Parser.ParserFactory;
import com.example.ragknowledgeassistant.rag.Splitter.Splitter;
import com.example.ragknowledgeassistant.rag.Store.RagVectorStore;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.ai.document.Document;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.nio.file.Path;
import java.time.LocalDateTime;
import java.util.List;

@Service
public class DocumentVectorizationService {

    private static final Logger log = LoggerFactory.getLogger(DocumentVectorizationService.class);
    private static final int CHUNK_SIZE = 800;
    private static final int CHUNK_OVERLAP = 150;

    private final ParserFactory parserFactory;
    private final Cleaner cleaner;
    private final Splitter splitter;
    private final RagVectorStore ragVectorStore;
    private final ChunkTextRepository chunkTextRepository;
    private final KnowledgeDocumentRepository knowledgeDocumentRepository;

    public DocumentVectorizationService(
            ParserFactory parserFactory,
            @Qualifier("pdfDocumentCleaner") Cleaner cleaner,
            @Qualifier("customSplitter") Splitter splitter,
            RagVectorStore ragVectorStore,
            ChunkTextRepository chunkTextRepository,
            KnowledgeDocumentRepository knowledgeDocumentRepository
    ) {
        this.parserFactory = parserFactory;
        this.cleaner = cleaner;
        this.splitter = splitter;
        this.ragVectorStore = ragVectorStore;
        this.chunkTextRepository = chunkTextRepository;
        this.knowledgeDocumentRepository = knowledgeDocumentRepository;
    }

    public KnowledgeDocument vectorize(KnowledgeDocument document) {
        MultipartFile multipartFile = new PathMultipartFile(
                Path.of(document.storagePath()),
                document.originalFileName(),
                document.contentType()
        );
        return vectorize(document, multipartFile);
    }

    public KnowledgeDocument vectorize(KnowledgeDocument document, MultipartFile file) {
        long start = System.nanoTime();
        String fileId = document.id().toString();
        try {
            log.info("Start document vectorization: documentId={}, kbId={}, file={}",
                    document.id(), document.knowledgeBaseId(), document.originalFileName());

            knowledgeDocumentRepository.updateVectorizationRequest(
                    document.id(),
                    DocumentStatus.PROCESSING_VECTORIZATION,
                    document.vectorizationRequestCount(),
                    LocalDateTime.now(),
                    null
            );

            ragVectorStore.deleteByFilter("file_id == '" + fileId + "'");
            chunkTextRepository.deleteByDocumentId(document.id());

            List<Document> parsed = parserFactory.documents(file, document.knowledgeBaseId(), fileId);
            List<Document> cleaned = cleaner.cleaner(parsed);
            List<Document> chunks = splitter.documentSplitter(cleaned, CHUNK_SIZE, CHUNK_OVERLAP);

            chunkTextRepository.saveAll(document.knowledgeBaseId(), document.id(), chunks);
            ragVectorStore.add(chunks);

            KnowledgeDocument updated = knowledgeDocumentRepository.updateVectorizationRequest(
                    document.id(),
                    DocumentStatus.VECTORIZED,
                    document.vectorizationRequestCount(),
                    LocalDateTime.now(),
                    null
            );

            log.info("Document vectorization completed: documentId={}, parsed={}, chunks={}, elapsedMs={}",
                    document.id(), parsed.size(), chunks.size(), (System.nanoTime() - start) / 1_000_000);
            return updated;
        } catch (Exception exception) {
            KnowledgeDocument failed = knowledgeDocumentRepository.updateVectorizationRequest(
                    document.id(),
                    DocumentStatus.VECTORIZATION_FAILED,
                    document.vectorizationRequestCount(),
                    LocalDateTime.now(),
                    exception.getMessage()
            );
            log.error("Document vectorization failed: documentId={}", document.id(), exception);
            return failed;
        }
    }
}
