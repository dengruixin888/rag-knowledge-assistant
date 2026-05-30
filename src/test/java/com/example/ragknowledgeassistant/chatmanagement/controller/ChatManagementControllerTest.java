package com.example.ragknowledgeassistant.chatmanagement.controller;

import com.example.ragknowledgeassistant.chatmanagement.dto.AskChatRequest;
import com.example.ragknowledgeassistant.chatmanagement.dto.ChatAnswerResponse;
import com.example.ragknowledgeassistant.chatmanagement.dto.ChatMessageResponse;
import com.example.ragknowledgeassistant.chatmanagement.dto.ChatSessionResponse;
import com.example.ragknowledgeassistant.chatmanagement.dto.CreateChatSessionRequest;
import com.example.ragknowledgeassistant.chatmanagement.exception.ChatSessionNotFoundException;
import com.example.ragknowledgeassistant.chatmanagement.service.ChatManagementService;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import reactor.core.publisher.Flux;

import java.time.LocalDateTime;
import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(ChatManagementController.class)
@Import(ChatManagementExceptionHandler.class)
class ChatManagementControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockBean
    private ChatManagementService chatManagementService;

    @Test
    void shouldCreateSession() throws Exception {
        LocalDateTime now = LocalDateTime.now();
        ChatSessionResponse response = new ChatSessionResponse(1L, "Java 会话", "你是老师", now, now);

        when(chatManagementService.createSession(any(CreateChatSessionRequest.class))).thenReturn(response);

        mockMvc.perform(post("/chat-sessions")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(new CreateChatSessionRequest("Java 会话", "你是老师"))))
                .andExpect(status().isCreated())
                .andExpect(header().string("Location", "/chat-sessions/1"))
                .andExpect(jsonPath("$.title").value("Java 会话"));
    }

    @Test
    void shouldAskQuestion() throws Exception {
        LocalDateTime now = LocalDateTime.now();
        ChatAnswerResponse response = new ChatAnswerResponse(
                new ChatMessageResponse(1L, 2L, "USER", "你好", now),
                new ChatMessageResponse(2L, 2L, "ASSISTANT", "你好呀", now.plusSeconds(1))
        );

        when(chatManagementService.ask(any(Long.class), any(AskChatRequest.class))).thenReturn(response);

        mockMvc.perform(post("/chat-sessions/2/messages")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(new AskChatRequest("你好"))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.assistantMessage.content").value("你好呀"));
    }

    @Test
    void shouldGetSessionHistory() throws Exception {
        LocalDateTime now = LocalDateTime.now();
        List<ChatMessageResponse> history = List.of(
                new ChatMessageResponse(1L, 3L, "USER", "问题", now),
                new ChatMessageResponse(2L, 3L, "ASSISTANT", "回答", now.plusSeconds(1))
        );

        when(chatManagementService.history(3L)).thenReturn(history);

        mockMvc.perform(get("/chat-sessions/3/messages"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(2))
                .andExpect(jsonPath("$[1].role").value("ASSISTANT"));
    }

    @Test
    void shouldGetSessionInfo() throws Exception {
        LocalDateTime now = LocalDateTime.now();
        ChatSessionResponse response = new ChatSessionResponse(4L, "会话标题", null, now, now);

        when(chatManagementService.getSession(4L)).thenReturn(response);

        mockMvc.perform(get("/chat-sessions/4"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.title").value("会话标题"));
    }

    @Test
    void shouldReturnNotFoundWhenSessionDoesNotExist() throws Exception {
        doThrow(new ChatSessionNotFoundException(5L)).when(chatManagementService).getSession(5L);

        mockMvc.perform(get("/chat-sessions/5"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.code").value("CHAT_SESSION_NOT_FOUND"));
    }

    @Test
    void shouldValidateEmptyQuestion() throws Exception {
        mockMvc.perform(post("/chat-sessions/2/messages")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(new AskChatRequest("   "))))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.code").value("VALIDATION_ERROR"));
    }
}
