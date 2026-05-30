package com.example.ragknowledgeassistant.documentmanagement.service;

import com.example.ragknowledgeassistant.documentmanagement.dto.DocumentResponse;
import com.example.ragknowledgeassistant.documentmanagement.exception.DocumentNotFoundException;
import com.example.ragknowledgeassistant.documentmanagement.exception.UnsupportedDocumentTypeException;
import com.example.ragknowledgeassistant.documentmanagement.model.DocumentStatus;
import com.example.ragknowledgeassistant.documentmanagement.model.KnowledgeDocument;
import com.example.ragknowledgeassistant.documentmanagement.model.NewKnowledgeDocument;
import com.example.ragknowledgeassistant.documentmanagement.repository.KnowledgeDocumentRepository;
import com.example.ragknowledgeassistant.documentmanagement.storage.DocumentStorageService;
import com.example.ragknowledgeassistant.documentmanagement.storage.StoredFile;
import com.example.ragknowledgeassistant.knowledgebase.exception.KnowledgeBaseNotFoundException;
import com.example.ragknowledgeassistant.knowledgebase.repository.KnowledgeBaseRepository;
import com.example.ragknowledgeassistant.rag.Store.RagVectorStore;
import com.example.ragknowledgeassistant.rag.indexing.DocumentVectorizationTaskExecutor;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;
import org.springframework.web.multipart.MultipartFile;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Objects;
import java.util.Set;
import java.util.UUID;

@Service
public class DocumentManagementService {

    private static final Set<String> SUPPORTED_EXTENSIONS = Set.of(
            "pdf", "txt", "md", "doc", "docx", "json"
    );

    private final KnowledgeBaseRepository knowledgeBaseRepository;
    private final KnowledgeDocumentRepository knowledgeDocumentRepository;
    private final DocumentStorageService documentStorageService;
    private final DocumentVectorizationTaskExecutor documentVectorizationTaskExecutor;
    private final RagVectorStore ragVectorStore;

    public DocumentManagementService(
            KnowledgeBaseRepository knowledgeBaseRepository,
            KnowledgeDocumentRepository knowledgeDocumentRepository,
            DocumentStorageService documentStorageService,
            DocumentVectorizationTaskExecutor documentVectorizationTaskExecutor,
            RagVectorStore ragVectorStore
    ) {
        this.knowledgeBaseRepository = knowledgeBaseRepository;
        this.knowledgeDocumentRepository = knowledgeDocumentRepository;
        this.documentStorageService = documentStorageService;
        this.documentVectorizationTaskExecutor = documentVectorizationTaskExecutor;
        this.ragVectorStore = ragVectorStore;
    }

    public DocumentResponse upload(Long knowledgeBaseId, MultipartFile file) {
        ensureKnowledgeBaseExists(knowledgeBaseId);
        validateFile(file);

        String originalFileName = normalizeOriginalFileName(file.getOriginalFilename());
        String extension = extractExtension(originalFileName);
        String storedFileName = UUID.randomUUID() + "." + extension;
        LocalDateTime now = LocalDateTime.now();

        StoredFile storedFile = documentStorageService.store(knowledgeBaseId, file, storedFileName);

        try {
            NewKnowledgeDocument newKnowledgeDocument = new NewKnowledgeDocument(
                    knowledgeBaseId,
                    originalFileName,
                    storedFile.storedFileName(),
                    file.getContentType(),
                    file.getSize(),
                    storedFile.absolutePath(),
                    DocumentStatus.PENDING_VECTORIZATION,
                    1,
                    now,
                    null
            );

            KnowledgeDocument knowledgeDocument = knowledgeDocumentRepository.save(newKnowledgeDocument);
            documentVectorizationTaskExecutor.vectorizeAsync(knowledgeDocument);
            return toResponse(knowledgeDocument);
        } catch (RuntimeException exception) {
            safeDeleteStoredFile(storedFile.absolutePath());
            throw exception;
        }
    }

    public List<DocumentResponse> list(Long knowledgeBaseId, String keyword, DocumentStatus status) {
        ensureKnowledgeBaseExists(knowledgeBaseId);
        return knowledgeDocumentRepository.findByKnowledgeBaseId(knowledgeBaseId, keyword, status)
                .stream()
                .map(this::toResponse)
                .toList();
    }

    public DocumentResponse getStatus(Long documentId) {
        return toResponse(getRequiredDocument(documentId));
    }

    public void delete(Long documentId) {
        KnowledgeDocument document = getRequiredDocument(documentId);
        documentStorageService.delete(document.storagePath());
        ragVectorStore.deleteByFilter("file_id == '" + documentId + "'");

        if (!knowledgeDocumentRepository.deleteById(documentId)) {
            throw new DocumentNotFoundException(documentId);
        }
    }

    public DocumentResponse revectorize(Long documentId) {
        KnowledgeDocument document = getRequiredDocument(documentId);
        KnowledgeDocument updatedDocument = knowledgeDocumentRepository.updateVectorizationRequest(
                documentId,
                DocumentStatus.PENDING_VECTORIZATION,
                document.vectorizationRequestCount() + 1,
                LocalDateTime.now(),
                null
        );
        documentVectorizationTaskExecutor.vectorizeAsync(updatedDocument);
        return toResponse(updatedDocument);
    }

    private void ensureKnowledgeBaseExists(Long knowledgeBaseId) {
        knowledgeBaseRepository.findById(knowledgeBaseId)
                .orElseThrow(() -> new KnowledgeBaseNotFoundException(knowledgeBaseId));
    }

    private KnowledgeDocument getRequiredDocument(Long documentId) {
        return knowledgeDocumentRepository.findById(documentId)
                .orElseThrow(() -> new DocumentNotFoundException(documentId));
    }

    private void validateFile(MultipartFile file) {
        if (file == null || file.isEmpty()) {
            throw new IllegalArgumentException("上传文件不能为空");
        }

        String originalFileName = normalizeOriginalFileName(file.getOriginalFilename());
        String extension = extractExtension(originalFileName);
        if (!SUPPORTED_EXTENSIONS.contains(extension)) {
            throw new UnsupportedDocumentTypeException(originalFileName);
        }
    }

    private String normalizeOriginalFileName(String originalFileName) {
        String fileName = StringUtils.cleanPath(Objects.requireNonNullElse(originalFileName, "document"));
        fileName = fileName.replace("\\", "/");
        if (fileName.contains("/")) {
            fileName = fileName.substring(fileName.lastIndexOf("/") + 1);
        }
        if (!StringUtils.hasText(fileName)) {
            return "document";
        }
        return fileName.trim();
    }

    private String extractExtension(String fileName) {
        int lastDotIndex = fileName.lastIndexOf('.');
        if (lastDotIndex < 0 || lastDotIndex == fileName.length() - 1) {
            throw new UnsupportedDocumentTypeException(fileName);
        }
        return fileName.substring(lastDotIndex + 1).toLowerCase();
    }

    private void safeDeleteStoredFile(String storagePath) {
        try {
            documentStorageService.delete(storagePath);
        } catch (RuntimeException ignored) {
            // Keep the original upload/save exception as the primary failure.
        }
    }

    private DocumentResponse toResponse(KnowledgeDocument document) {
        return new DocumentResponse(
                document.id(),
                document.knowledgeBaseId(),
                document.originalFileName(),
                document.contentType(),
                document.fileSize(),
                document.status().name(),
                buildStatusMessage(document),
                document.vectorizationRequestCount(),
                document.lastVectorizationRequestedAt(),
                document.lastErrorMessage(),
                document.createdAt(),
                document.updatedAt()
        );
    }

    private String buildStatusMessage(KnowledgeDocument document) {
        return switch (document.status()) {
            case PENDING_VECTORIZATION -> document.vectorizationRequestCount() != null
                    && document.vectorizationRequestCount() > 1
                    ? "文档已重新加入向量化队列。"
                    : "文档已上传，等待向量化。";
            case PROCESSING_VECTORIZATION -> "文档正在向量化处理中。";
            case VECTORIZED -> "文档已完成向量化。";
            case VECTORIZATION_FAILED -> "文档向量化失败，可以重新发起向量化。";
        };
    }
}
