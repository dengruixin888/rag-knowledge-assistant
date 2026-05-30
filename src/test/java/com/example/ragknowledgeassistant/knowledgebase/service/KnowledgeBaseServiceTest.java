package com.example.ragknowledgeassistant.knowledgebase.service;

import com.example.ragknowledgeassistant.documentmanagement.repository.KnowledgeDocumentRepository;
import com.example.ragknowledgeassistant.knowledgebase.dto.CreateKnowledgeBaseRequest;
import com.example.ragknowledgeassistant.knowledgebase.dto.KnowledgeBaseResponse;
import com.example.ragknowledgeassistant.knowledgebase.exception.DuplicateKnowledgeBaseException;
import com.example.ragknowledgeassistant.knowledgebase.exception.KnowledgeBaseHasDocumentsException;
import com.example.ragknowledgeassistant.knowledgebase.exception.KnowledgeBaseNotFoundException;
import com.example.ragknowledgeassistant.knowledgebase.model.KnowledgeBase;
import com.example.ragknowledgeassistant.knowledgebase.repository.KnowledgeBaseRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class KnowledgeBaseServiceTest {

    @Mock
    private KnowledgeBaseRepository knowledgeBaseRepository;

    @Mock
    private KnowledgeDocumentRepository knowledgeDocumentRepository;

    @InjectMocks
    private KnowledgeBaseService knowledgeBaseService;

    @Test
    void shouldCreateKnowledgeBase() {
        CreateKnowledgeBaseRequest request = new CreateKnowledgeBaseRequest("  Java 面试题库  ", "  常见八股和项目题  ");
        LocalDateTime now = LocalDateTime.now();
        KnowledgeBase knowledgeBase = new KnowledgeBase(1L, "Java 面试题库", "常见八股和项目题", now, now);

        when(knowledgeBaseRepository.existsByName("Java 面试题库")).thenReturn(false);
        when(knowledgeBaseRepository.save("Java 面试题库", "常见八股和项目题")).thenReturn(knowledgeBase);

        KnowledgeBaseResponse response = knowledgeBaseService.create(request);

        assertEquals(1L, response.id());
        assertEquals("Java 面试题库", response.name());
        assertEquals("常见八股和项目题", response.description());
    }

    @Test
    void shouldStoreNullWhenDescriptionIsBlank() {
        CreateKnowledgeBaseRequest request = new CreateKnowledgeBaseRequest("后端知识库", "   ");
        LocalDateTime now = LocalDateTime.now();
        KnowledgeBase knowledgeBase = new KnowledgeBase(2L, "后端知识库", null, now, now);

        when(knowledgeBaseRepository.existsByName("后端知识库")).thenReturn(false);
        when(knowledgeBaseRepository.save("后端知识库", null)).thenReturn(knowledgeBase);

        KnowledgeBaseResponse response = knowledgeBaseService.create(request);

        assertNull(response.description());
    }

    @Test
    void shouldRejectDuplicateName() {
        CreateKnowledgeBaseRequest request = new CreateKnowledgeBaseRequest("算法题库", null);

        when(knowledgeBaseRepository.existsByName("算法题库")).thenReturn(true);

        assertThrows(DuplicateKnowledgeBaseException.class, () -> knowledgeBaseService.create(request));
    }

    @Test
    void shouldReturnKnowledgeBaseById() {
        LocalDateTime now = LocalDateTime.now();
        KnowledgeBase knowledgeBase = new KnowledgeBase(3L, "RAG 资料库", "自己学习用", now, now);

        when(knowledgeBaseRepository.findById(3L)).thenReturn(Optional.of(knowledgeBase));

        KnowledgeBaseResponse response = knowledgeBaseService.getById(3L);

        assertEquals("RAG 资料库", response.name());
    }

    @Test
    void shouldThrowWhenKnowledgeBaseDoesNotExist() {
        when(knowledgeBaseRepository.findById(99L)).thenReturn(Optional.empty());

        assertThrows(KnowledgeBaseNotFoundException.class, () -> knowledgeBaseService.getById(99L));
    }

    @Test
    void shouldListKnowledgeBases() {
        LocalDateTime now = LocalDateTime.now();
        List<KnowledgeBase> knowledgeBases = List.of(
                new KnowledgeBase(1L, "Java", null, now, now),
                new KnowledgeBase(2L, "Spring", "框架资料", now, now)
        );

        when(knowledgeBaseRepository.findAll("面试")).thenReturn(knowledgeBases);

        List<KnowledgeBaseResponse> responses = knowledgeBaseService.list("面试");

        assertEquals(2, responses.size());
        verify(knowledgeBaseRepository).findAll("面试");
    }

    @Test
    void shouldDeleteKnowledgeBase() {
        LocalDateTime now = LocalDateTime.now();
        KnowledgeBase knowledgeBase = new KnowledgeBase(4L, "文档库", null, now, now);

        when(knowledgeBaseRepository.findById(4L)).thenReturn(Optional.of(knowledgeBase));
        when(knowledgeDocumentRepository.countByKnowledgeBaseId(4L)).thenReturn(0L);
        when(knowledgeBaseRepository.deleteById(4L)).thenReturn(true);

        knowledgeBaseService.deleteById(4L);

        verify(knowledgeBaseRepository).deleteById(4L);
    }

    @Test
    void shouldRejectDeleteWhenKnowledgeBaseStillHasDocuments() {
        LocalDateTime now = LocalDateTime.now();
        KnowledgeBase knowledgeBase = new KnowledgeBase(5L, "Java 项目库", null, now, now);

        when(knowledgeBaseRepository.findById(5L)).thenReturn(Optional.of(knowledgeBase));
        when(knowledgeDocumentRepository.countByKnowledgeBaseId(5L)).thenReturn(2L);

        assertThrows(KnowledgeBaseHasDocumentsException.class, () -> knowledgeBaseService.deleteById(5L));
    }

    @Test
    void shouldThrowWhenDeletingMissingKnowledgeBase() {
        when(knowledgeBaseRepository.findById(6L)).thenReturn(Optional.empty());

        assertThrows(KnowledgeBaseNotFoundException.class, () -> knowledgeBaseService.deleteById(6L));
    }
}
