package com.example.ragknowledgeassistant.documentmanagement.controller;

import com.example.ragknowledgeassistant.documentmanagement.dto.DocumentResponse;
import com.example.ragknowledgeassistant.documentmanagement.exception.DocumentNotFoundException;
import com.example.ragknowledgeassistant.documentmanagement.service.DocumentManagementService;
import com.example.ragknowledgeassistant.knowledgebase.exception.KnowledgeBaseNotFoundException;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.test.web.servlet.MockMvc;

import java.time.LocalDateTime;
import java.util.List;

import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.multipart;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(DocumentManagementController.class)
@Import(DocumentManagementExceptionHandler.class)
class DocumentManagementControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private DocumentManagementService documentManagementService;

    @Test
    void shouldUploadDocument() throws Exception {
        LocalDateTime now = LocalDateTime.now();
        DocumentResponse response = new DocumentResponse(
                1L, 2L, "java.pdf", "application/pdf", 123L,
                "PENDING_VECTORIZATION", "等待向量化", 1, now, null, now, now
        );

        MockMultipartFile file = new MockMultipartFile(
                "file",
                "java.pdf",
                MediaType.APPLICATION_PDF_VALUE,
                "pdf".getBytes()
        );

        when(documentManagementService.upload(2L, file)).thenReturn(response);

        mockMvc.perform(multipart("/knowledge-bases/2/documents").file(file))
                .andExpect(status().isCreated())
                .andExpect(header().string("Location", "/documents/1/status"))
                .andExpect(jsonPath("$.id").value(1L))
                .andExpect(jsonPath("$.fileName").value("java.pdf"));
    }

    @Test
    void shouldListDocuments() throws Exception {
        LocalDateTime now = LocalDateTime.now();
        List<DocumentResponse> responses = List.of(
                new DocumentResponse(1L, 2L, "a.pdf", "application/pdf", 10L,
                        "PENDING_VECTORIZATION", "等待向量化", 1, now, null, now, now),
                new DocumentResponse(2L, 2L, "b.txt", "text/plain", 20L,
                        "VECTORIZED", "已完成向量化", 2, now, null, now, now)
        );

        when(documentManagementService.list(2L, "java", null)).thenReturn(responses);

        mockMvc.perform(get("/knowledge-bases/2/documents").param("keyword", "java"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(2))
                .andExpect(jsonPath("$[1].fileName").value("b.txt"));
    }

    @Test
    void shouldGetDocumentStatus() throws Exception {
        LocalDateTime now = LocalDateTime.now();
        DocumentResponse response = new DocumentResponse(
                5L, 2L, "notes.md", "text/markdown", 50L,
                "VECTORIZED", "已完成向量化", 2, now, null, now, now
        );

        when(documentManagementService.getStatus(5L)).thenReturn(response);

        mockMvc.perform(get("/documents/5/status"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("VECTORIZED"));
    }

    @Test
    void shouldDeleteDocument() throws Exception {
        mockMvc.perform(delete("/documents/6"))
                .andExpect(status().isNoContent());
    }

    @Test
    void shouldRevectorizeDocument() throws Exception {
        LocalDateTime now = LocalDateTime.now();
        DocumentResponse response = new DocumentResponse(
                7L, 2L, "resume.pdf", "application/pdf", 90L,
                "PENDING_VECTORIZATION", "已重新加入向量化队列", 3, now, null, now, now
        );

        when(documentManagementService.revectorize(7L)).thenReturn(response);

        mockMvc.perform(post("/documents/7/revectorize"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.vectorizationRequestCount").value(3));
    }

    @Test
    void shouldReturnNotFoundWhenDocumentDoesNotExist() throws Exception {
        doThrow(new DocumentNotFoundException(8L)).when(documentManagementService).getStatus(8L);

        mockMvc.perform(get("/documents/8/status"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.code").value("DOCUMENT_NOT_FOUND"));
    }

    @Test
    void shouldReturnNotFoundWhenKnowledgeBaseDoesNotExist() throws Exception {
        doThrow(new KnowledgeBaseNotFoundException(11L)).when(documentManagementService).list(eq(11L), eq(null), eq(null));

        mockMvc.perform(get("/knowledge-bases/11/documents"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.code").value("KNOWLEDGE_BASE_NOT_FOUND"));
    }
}
