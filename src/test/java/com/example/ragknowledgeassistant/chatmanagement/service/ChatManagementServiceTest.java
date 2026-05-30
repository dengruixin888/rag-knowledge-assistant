package com.example.ragknowledgeassistant.chatmanagement.service;

import com.example.ragknowledgeassistant.chatmanagement.dto.AskChatRequest;
import com.example.ragknowledgeassistant.chatmanagement.dto.ChatAnswerResponse;
import com.example.ragknowledgeassistant.chatmanagement.dto.ChatMessageResponse;
import com.example.ragknowledgeassistant.chatmanagement.dto.ChatSessionResponse;
import com.example.ragknowledgeassistant.chatmanagement.dto.CreateChatSessionRequest;
import com.example.ragknowledgeassistant.chatmanagement.exception.ChatSessionNotFoundException;
import com.example.ragknowledgeassistant.chatmanagement.gateway.ChatGateway;
import com.example.ragknowledgeassistant.chatmanagement.model.ChatMessage;
import com.example.ragknowledgeassistant.chatmanagement.model.ChatMessageRole;
import com.example.ragknowledgeassistant.chatmanagement.model.ChatSession;
import com.example.ragknowledgeassistant.chatmanagement.model.NewChatMessage;
import com.example.ragknowledgeassistant.chatmanagement.repository.ChatMessageRepository;
import com.example.ragknowledgeassistant.chatmanagement.repository.ChatSessionRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import reactor.core.publisher.Flux;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class ChatManagementServiceTest {

    @Mock
    private ChatSessionRepository chatSessionRepository;

    @Mock
    private ChatMessageRepository chatMessageRepository;

    @Mock
    private ChatGateway chatGateway;

    @InjectMocks
    private ChatManagementService chatManagementService;

    @Test
    void shouldCreateSession() {
        LocalDateTime now = LocalDateTime.now();
        ChatSession session = new ChatSession(1L, "Java 会话", "你是老师", now, now);

        when(chatSessionRepository.save("Java 会话", "你是老师")).thenReturn(session);

        ChatSessionResponse response = chatManagementService.createSession(
                new CreateChatSessionRequest("Java 会话", "你是老师")
        );

        assertEquals(1L, response.id());
        assertEquals("Java 会话", response.title());
    }

    @Test
    void shouldUseDefaultTitleWhenCreatingSession() {
        LocalDateTime now = LocalDateTime.now();
        ChatSession session = new ChatSession(2L, "新建会话", null, now, now);

        when(chatSessionRepository.save("新建会话", null)).thenReturn(session);

        ChatSessionResponse response = chatManagementService.createSession(
                new CreateChatSessionRequest("   ", "   ")
        );

        assertEquals("新建会话", response.title());
    }

    @Test
    void shouldAskQuestion() {
        LocalDateTime now = LocalDateTime.now();
        ChatSession session = new ChatSession(3L, "面试会话", null, now, now);
        ChatMessage userMessage = new ChatMessage(10L, 3L, ChatMessageRole.USER, "Java 是什么？", now);
        ChatMessage assistantMessage = new ChatMessage(11L, 3L, ChatMessageRole.ASSISTANT, "Java 是一门编程语言。", now.plusSeconds(1));

        when(chatSessionRepository.findById(3L)).thenReturn(Optional.of(session));
        when(chatMessageRepository.findRecentBySessionId(3L, 20)).thenReturn(List.of());
        when(chatGateway.answer(null, List.of(), "Java 是什么？")).thenReturn("Java 是一门编程语言。");
        when(chatMessageRepository.save(any(NewChatMessage.class)))
                .thenReturn(userMessage)
                .thenReturn(assistantMessage);

        ChatAnswerResponse response = chatManagementService.ask(3L, new AskChatRequest("Java 是什么？"));

        assertEquals("USER", response.userMessage().role());
        assertEquals("Java 是一门编程语言。", response.assistantMessage().content());
        verify(chatSessionRepository).updateTimestamp(3L);
    }

    @Test
    void shouldStreamAnswerAndPersistAssistantMessageAfterComplete() {
        LocalDateTime now = LocalDateTime.now();
        ChatSession session = new ChatSession(4L, "流式会话", null, now, now);
        ChatMessage userMessage = new ChatMessage(20L, 4L, ChatMessageRole.USER, "你好", now);
        ChatMessage assistantMessage = new ChatMessage(21L, 4L, ChatMessageRole.ASSISTANT, "你好呀", now.plusSeconds(1));

        when(chatSessionRepository.findById(4L)).thenReturn(Optional.of(session));
        when(chatMessageRepository.findRecentBySessionId(4L, 20)).thenReturn(List.of());
        when(chatMessageRepository.save(any(NewChatMessage.class)))
                .thenReturn(userMessage)
                .thenReturn(assistantMessage);
        when(chatGateway.streamAnswer(null, List.of(), "你好")).thenReturn(Flux.just("你", "好", "呀"));

        List<String> chunks = chatManagementService.streamAsk(4L, new AskChatRequest("你好")).collectList().block();

        assertEquals(List.of("你", "好", "呀"), chunks);
        verify(chatSessionRepository).updateTimestamp(4L);

        ArgumentCaptor<NewChatMessage> captor = ArgumentCaptor.forClass(NewChatMessage.class);
        verify(chatMessageRepository, times(2)).save(captor.capture());
        assertEquals(ChatMessageRole.ASSISTANT, captor.getAllValues().get(1).role());
        assertEquals("你好呀", captor.getAllValues().get(1).content());
    }

    @Test
    void shouldReturnHistory() {
        LocalDateTime now = LocalDateTime.now();
        ChatSession session = new ChatSession(5L, "历史会话", null, now, now);
        List<ChatMessage> messages = List.of(
                new ChatMessage(1L, 5L, ChatMessageRole.USER, "问题1", now),
                new ChatMessage(2L, 5L, ChatMessageRole.ASSISTANT, "回答1", now.plusSeconds(1))
        );

        when(chatSessionRepository.findById(5L)).thenReturn(Optional.of(session));
        when(chatMessageRepository.findBySessionId(5L)).thenReturn(messages);

        List<ChatMessageResponse> history = chatManagementService.history(5L);

        assertEquals(2, history.size());
        assertEquals("ASSISTANT", history.get(1).role());
    }

    @Test
    void shouldThrowWhenSessionDoesNotExist() {
        when(chatSessionRepository.findById(99L)).thenReturn(Optional.empty());

        assertThrows(ChatSessionNotFoundException.class, () -> chatManagementService.getSession(99L));
    }
}
