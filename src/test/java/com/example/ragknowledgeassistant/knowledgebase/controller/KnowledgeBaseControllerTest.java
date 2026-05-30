package com.example.ragknowledgeassistant.knowledgebase.controller;

import com.example.ragknowledgeassistant.knowledgebase.dto.CreateKnowledgeBaseRequest;
import com.example.ragknowledgeassistant.knowledgebase.dto.KnowledgeBaseResponse;
import com.example.ragknowledgeassistant.knowledgebase.exception.KnowledgeBaseHasDocumentsException;
import com.example.ragknowledgeassistant.knowledgebase.exception.KnowledgeBaseNotFoundException;
import com.example.ragknowledgeassistant.knowledgebase.service.KnowledgeBaseService;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.time.LocalDateTime;
import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(KnowledgeBaseController.class)
@Import(KnowledgeBaseExceptionHandler.class)
class KnowledgeBaseControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockBean
    private KnowledgeBaseService knowledgeBaseService;

    @Test
    void shouldCreateKnowledgeBase() throws Exception {
        LocalDateTime now = LocalDateTime.now();
        KnowledgeBaseResponse response = new KnowledgeBaseResponse(1L, "Java 题库", "面试准备", now, now);

        when(knowledgeBaseService.create(any(CreateKnowledgeBaseRequest.class))).thenReturn(response);

        mockMvc.perform(post("/knowledge-bases")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(new CreateKnowledgeBaseRequest("Java 题库", "面试准备"))))
                .andExpect(status().isCreated())
                .andExpect(header().string("Location", "/knowledge-bases/1"))
                .andExpect(jsonPath("$.id").value(1L))
                .andExpect(jsonPath("$.name").value("Java 题库"));
    }

    @Test
    void shouldRejectBlankName() throws Exception {
        mockMvc.perform(post("/knowledge-bases")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(new CreateKnowledgeBaseRequest("   ", "描述"))))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.code").value("VALIDATION_ERROR"));
    }

    @Test
    void shouldGetKnowledgeBaseById() throws Exception {
        LocalDateTime now = LocalDateTime.now();
        KnowledgeBaseResponse response = new KnowledgeBaseResponse(2L, "Spring 题库", null, now, now);

        when(knowledgeBaseService.getById(2L)).thenReturn(response);

        mockMvc.perform(get("/knowledge-bases/2"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(2L))
                .andExpect(jsonPath("$.name").value("Spring 题库"));
    }

    @Test
    void shouldListKnowledgeBases() throws Exception {
        LocalDateTime now = LocalDateTime.now();
        List<KnowledgeBaseResponse> responses = List.of(
                new KnowledgeBaseResponse(1L, "Java", null, now, now),
                new KnowledgeBaseResponse(2L, "Redis", "缓存", now, now)
        );

        when(knowledgeBaseService.list("后端")).thenReturn(responses);

        mockMvc.perform(get("/knowledge-bases").param("keyword", "后端"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(2))
                .andExpect(jsonPath("$[1].name").value("Redis"));
    }

    @Test
    void shouldDeleteKnowledgeBase() throws Exception {
        mockMvc.perform(delete("/knowledge-bases/3"))
                .andExpect(status().isNoContent());
    }

    @Test
    void shouldReturnNotFoundWhenDeletingMissingKnowledgeBase() throws Exception {
        doThrow(new KnowledgeBaseNotFoundException(9L)).when(knowledgeBaseService).deleteById(9L);

        mockMvc.perform(delete("/knowledge-bases/9"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.code").value("KNOWLEDGE_BASE_NOT_FOUND"));
    }

    @Test
    void shouldReturnConflictWhenKnowledgeBaseStillHasDocuments() throws Exception {
        doThrow(new KnowledgeBaseHasDocumentsException(10L)).when(knowledgeBaseService).deleteById(10L);

        mockMvc.perform(delete("/knowledge-bases/10"))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.code").value("KNOWLEDGE_BASE_HAS_DOCUMENTS"));
    }
}
