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
import com.example.ragknowledgeassistant.knowledgebase.model.KnowledgeBase;
import com.example.ragknowledgeassistant.knowledgebase.repository.KnowledgeBaseRepository;
import com.example.ragknowledgeassistant.rag.Store.RagVectorStore;
import com.example.ragknowledgeassistant.rag.indexing.DocumentVectorizationTaskExecutor;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.mock.web.MockMultipartFile;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.doNothing;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class DocumentManagementServiceTest {

    @Mock
    private KnowledgeBaseRepository knowledgeBaseRepository;

    @Mock
    private KnowledgeDocumentRepository knowledgeDocumentRepository;

    @Mock
    private DocumentStorageService documentStorageService;

    @Mock
    private DocumentVectorizationTaskExecutor documentVectorizationTaskExecutor;

    @Mock
    private RagVectorStore ragVectorStore;

    @InjectMocks
    private DocumentManagementService documentManagementService;

    @Test
    void shouldUploadDocumentAndDispatchVectorizationTask() {
        MockMultipartFile file = new MockMultipartFile("file", "java-notes.pdf", "application/pdf", "hello".getBytes());
        LocalDateTime now = LocalDateTime.now();
        KnowledgeBase knowledgeBase = new KnowledgeBase(1L, "Java资料库", null, now, now);
        KnowledgeDocument savedDocument = document(11L, 1L, "java-notes.pdf", DocumentStatus.PENDING_VECTORIZATION, 1);

        when(knowledgeBaseRepository.findById(1L)).thenReturn(Optional.of(knowledgeBase));
        when(documentStorageService.store(eq(1L), eq(file), any(String.class)))
                .thenReturn(new StoredFile("generated.pdf", "E:/AI Student Project/storage/documents/knowledge-base-1/generated.pdf"));
        when(knowledgeDocumentRepository.save(any(NewKnowledgeDocument.class))).thenReturn(savedDocument);

        DocumentResponse response = documentManagementService.upload(1L, file);

        assertEquals(11L, response.id());
        assertEquals("java-notes.pdf", response.fileName());
        assertEquals("PENDING_VECTORIZATION", response.status());
        verify(documentVectorizationTaskExecutor).vectorizeAsync(savedDocument);

        ArgumentCaptor<NewKnowledgeDocument> captor = ArgumentCaptor.forClass(NewKnowledgeDocument.class);
        verify(knowledgeDocumentRepository).save(captor.capture());
        assertEquals("java-notes.pdf", captor.getValue().originalFileName());
    }

    @Test
    void shouldRejectUploadWhenKnowledgeBaseDoesNotExist() {
        MockMultipartFile file = new MockMultipartFile("file", "java-notes.pdf", "application/pdf", "hello".getBytes());
        when(knowledgeBaseRepository.findById(99L)).thenReturn(Optional.empty());

        assertThrows(KnowledgeBaseNotFoundException.class, () -> documentManagementService.upload(99L, file));
    }

    @Test
    void shouldRejectUnsupportedFileType() {
        MockMultipartFile file = new MockMultipartFile("file", "archive.zip", "application/zip", "zip".getBytes());
        LocalDateTime now = LocalDateTime.now();
        KnowledgeBase knowledgeBase = new KnowledgeBase(1L, "Java资料库", null, now, now);

        when(knowledgeBaseRepository.findById(1L)).thenReturn(Optional.of(knowledgeBase));

        assertThrows(UnsupportedDocumentTypeException.class, () -> documentManagementService.upload(1L, file));
    }

    @Test
    void shouldListDocuments() {
        LocalDateTime now = LocalDateTime.now();
        KnowledgeBase knowledgeBase = new KnowledgeBase(1L, "文档库", null, now, now);
        List<KnowledgeDocument> documents = List.of(
                document(1L, 1L, "a.pdf", DocumentStatus.PENDING_VECTORIZATION, 1),
                document(2L, 1L, "b.txt", DocumentStatus.VECTORIZED, 2)
        );

        when(knowledgeBaseRepository.findById(1L)).thenReturn(Optional.of(knowledgeBase));
        when(knowledgeDocumentRepository.findByKnowledgeBaseId(1L, "java", DocumentStatus.PENDING_VECTORIZATION))
                .thenReturn(documents);

        List<DocumentResponse> responses = documentManagementService.list(1L, "java", DocumentStatus.PENDING_VECTORIZATION);

        assertEquals(2, responses.size());
    }

    @Test
    void shouldGetDocumentStatus() {
        KnowledgeDocument document = document(7L, 1L, "notes.md", DocumentStatus.VECTORIZED, 2);

        when(knowledgeDocumentRepository.findById(7L)).thenReturn(Optional.of(document));

        DocumentResponse response = documentManagementService.getStatus(7L);

        assertEquals("VECTORIZED", response.status());
    }

    @Test
    void shouldDeleteDocument() {
        KnowledgeDocument document = document(8L, 1L, "notes.md", DocumentStatus.PENDING_VECTORIZATION, 1);

        when(knowledgeDocumentRepository.findById(8L)).thenReturn(Optional.of(document));
        doNothing().when(documentStorageService).delete("/tmp/notes.md");
        when(knowledgeDocumentRepository.deleteById(8L)).thenReturn(true);

        documentManagementService.delete(8L);

        verify(documentStorageService).delete("/tmp/notes.md");
        verify(ragVectorStore).deleteByFilter("file_id == '8'");
        verify(knowledgeDocumentRepository).deleteById(8L);
    }

    @Test
    void shouldThrowWhenDeletingMissingDocument() {
        when(knowledgeDocumentRepository.findById(9L)).thenReturn(Optional.empty());

        assertThrows(DocumentNotFoundException.class, () -> documentManagementService.delete(9L));
    }

    @Test
    void shouldRevectorizeDocumentAndDispatchTask() {
        KnowledgeDocument document = document(10L, 1L, "resume.pdf", DocumentStatus.VECTORIZATION_FAILED, 1);
        KnowledgeDocument updatedDocument = document(10L, 1L, "resume.pdf", DocumentStatus.PENDING_VECTORIZATION, 2);

        when(knowledgeDocumentRepository.findById(10L)).thenReturn(Optional.of(document));
        when(knowledgeDocumentRepository.updateVectorizationRequest(eq(10L), eq(DocumentStatus.PENDING_VECTORIZATION), eq(2), any(LocalDateTime.class), eq(null)))
                .thenReturn(updatedDocument);

        DocumentResponse response = documentManagementService.revectorize(10L);

        assertEquals("PENDING_VECTORIZATION", response.status());
        assertEquals(2, response.vectorizationRequestCount());
        verify(documentVectorizationTaskExecutor).vectorizeAsync(updatedDocument);
    }

    private KnowledgeDocument document(Long id, Long knowledgeBaseId, String fileName, DocumentStatus status, int requestCount) {
        LocalDateTime now = LocalDateTime.now();
        return new KnowledgeDocument(
                id,
                knowledgeBaseId,
                fileName,
                fileName,
                "application/pdf",
                100L,
                "/tmp/" + fileName,
                status,
                requestCount,
                now,
                null,
                now,
                now
        );
    }
}
