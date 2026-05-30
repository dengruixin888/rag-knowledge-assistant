package com.example.ragknowledgeassistant.chatmanagement.controller;

import com.example.ragknowledgeassistant.chatmanagement.dto.AskChatRequest;
import com.example.ragknowledgeassistant.chatmanagement.dto.ChatAnswerResponse;
import com.example.ragknowledgeassistant.chatmanagement.dto.ChatMessageResponse;
import com.example.ragknowledgeassistant.chatmanagement.dto.ChatSessionResponse;
import com.example.ragknowledgeassistant.chatmanagement.dto.CreateChatSessionRequest;
import com.example.ragknowledgeassistant.chatmanagement.service.ChatManagementService;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Min;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import reactor.core.publisher.Flux;

import java.net.URI;
import java.util.List;

/**
 * 这是问答管理接口层。
 *
 * 直接对外提供：
 * - 创建会话
 * - 普通提问
 * - 流式回答
 * - 历史消息查询
 */
@Validated
@RestController
@RequestMapping("/chat-sessions")
public class ChatManagementController {

    private final ChatManagementService chatManagementService;

    public ChatManagementController(ChatManagementService chatManagementService) {
        this.chatManagementService = chatManagementService;
    }

    /**
     * 创建新会话。
     */
    @PostMapping
    public ResponseEntity<ChatSessionResponse> createSession(
            @Valid @RequestBody CreateChatSessionRequest request
    ) {
        ChatSessionResponse response = chatManagementService.createSession(request);
        return ResponseEntity
                .created(URI.create("/chat-sessions/" + response.id()))
                .body(response);
    }

    /**
     * 查询单个会话信息。
     */
    @GetMapping("/{sessionId}")
    public ChatSessionResponse getSession(
            @PathVariable @Min(value = 1, message = "会话 id 必须大于 0") Long sessionId
    ) {
        return chatManagementService.getSession(sessionId);
    }

    /**
     * 普通提问。
     */
    @PostMapping("/{sessionId}/messages")
    public ChatAnswerResponse ask(
            @PathVariable @Min(value = 1, message = "会话 id 必须大于 0") Long sessionId,
            @Valid @RequestBody AskChatRequest request
    ) {
        return chatManagementService.ask(sessionId, request);
    }

    /**
     * 流式回答。
     *
     * 这里返回的是文本流。
     */
    @PostMapping(value = "/{sessionId}/messages/stream", produces = MediaType.TEXT_EVENT_STREAM_VALUE)
    public Flux<String> streamAsk(
            @PathVariable @Min(value = 1, message = "会话 id 必须大于 0") Long sessionId,
            @Valid @RequestBody AskChatRequest request
    ) {
        return chatManagementService.streamAsk(sessionId, request);
    }

    /**
     * 查询某个会话下的历史消息。
     */
    @GetMapping("/{sessionId}/messages")
    public List<ChatMessageResponse> history(
            @PathVariable @Min(value = 1, message = "会话 id 必须大于 0") Long sessionId
    ) {
        return chatManagementService.history(sessionId);
    }
}
