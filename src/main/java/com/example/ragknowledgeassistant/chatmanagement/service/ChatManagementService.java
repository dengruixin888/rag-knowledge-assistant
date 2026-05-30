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
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;
import reactor.core.publisher.Flux;

import java.util.List;

/**
 * 这是问答管理业务层。
 *
 * 它负责：
 * - 创建会话
 * - 保存用户消息
 * - 调用模型得到回答
 * - 保存助手消息
 * - 查询历史消息
 */
@Service
public class ChatManagementService {

    /**
     * 发给模型的历史消息数量上限。
     * 先做一个简单控制，避免上下文无限增长。
     */
    private static final int MAX_HISTORY_MESSAGES_FOR_MODEL = 20;

    private final ChatSessionRepository chatSessionRepository;
    private final ChatMessageRepository chatMessageRepository;
    private final ChatGateway chatGateway;

    public ChatManagementService(
            ChatSessionRepository chatSessionRepository,
            ChatMessageRepository chatMessageRepository,
            ChatGateway chatGateway
    ) {
        this.chatSessionRepository = chatSessionRepository;
        this.chatMessageRepository = chatMessageRepository;
        this.chatGateway = chatGateway;
    }

    /**
     * 创建新会话。
     *
     * 如果用户没传标题，就自动给一个默认标题。
     */
    public ChatSessionResponse createSession(CreateChatSessionRequest request) {
        String title = normalizeTitle(request.title());
        String systemPrompt = normalizeSystemPrompt(request.systemPrompt());
        ChatSession session = chatSessionRepository.save(title, systemPrompt);
        return toSessionResponse(session);
    }

    /**
     * 普通提问。
     *
     * 完整流程是：
     * 1. 检查会话是否存在
     * 2. 保存用户消息
     * 3. 读取最近历史消息
     * 4. 调用模型得到回答
     * 5. 保存助手消息
     * 6. 更新会话更新时间
     */
    public ChatAnswerResponse ask(Long sessionId, AskChatRequest request) {
        ChatSession session = getRequiredSession(sessionId);
        String normalizedMessage = request.message().trim();

        List<ChatMessage> historyMessages = chatMessageRepository.findRecentBySessionId(
                sessionId,
                MAX_HISTORY_MESSAGES_FOR_MODEL
        );

        ChatMessage userMessage = chatMessageRepository.save(
                new NewChatMessage(sessionId, ChatMessageRole.USER, normalizedMessage)
        );

        String assistantAnswer = chatGateway.answer(session.systemPrompt(), historyMessages, normalizedMessage);
        ChatMessage assistantMessage = chatMessageRepository.save(
                new NewChatMessage(sessionId, ChatMessageRole.ASSISTANT, assistantAnswer)
        );

        chatSessionRepository.updateTimestamp(sessionId);

        return new ChatAnswerResponse(
                toMessageResponse(userMessage),
                toMessageResponse(assistantMessage)
        );
    }

    /**
     * 流式回答。
     *
     * 这里和普通提问的区别在于：
     * - 模型返回的是一个 Flux<String>
     * - 我们需要一边向前端流式推送，一边把完整结果拼起来
     * - 流结束后再把助手完整回复存到数据库
     */
    public Flux<String> streamAsk(Long sessionId, AskChatRequest request) {
        ChatSession session = getRequiredSession(sessionId);
        String normalizedMessage = request.message().trim();

        List<ChatMessage> historyMessages = chatMessageRepository.findRecentBySessionId(
                sessionId,
                MAX_HISTORY_MESSAGES_FOR_MODEL
        );

        chatMessageRepository.save(new NewChatMessage(sessionId, ChatMessageRole.USER, normalizedMessage));

        StringBuilder fullAssistantAnswer = new StringBuilder();

        return chatGateway.streamAnswer(session.systemPrompt(), historyMessages, normalizedMessage)
                .doOnNext(fullAssistantAnswer::append)
                .doOnComplete(() -> {
                    chatMessageRepository.save(
                            new NewChatMessage(sessionId, ChatMessageRole.ASSISTANT, fullAssistantAnswer.toString())
                    );
                    chatSessionRepository.updateTimestamp(sessionId);
                });
    }

    /**
     * 查询某个会话下的所有历史消息。
     */
    public List<ChatMessageResponse> history(Long sessionId) {
        getRequiredSession(sessionId);
        return chatMessageRepository.findBySessionId(sessionId)
                .stream()
                .map(this::toMessageResponse)
                .toList();
    }

    /**
     * 查询单个会话基本信息。
     */
    public ChatSessionResponse getSession(Long sessionId) {
        return toSessionResponse(getRequiredSession(sessionId));
    }

    private ChatSession getRequiredSession(Long sessionId) {
        return chatSessionRepository.findById(sessionId)
                .orElseThrow(() -> new ChatSessionNotFoundException(sessionId));
    }

    private String normalizeTitle(String title) {
        if (!StringUtils.hasText(title)) {
            return "新建会话";
        }
        return title.trim();
    }

    private String normalizeSystemPrompt(String systemPrompt) {
        if (!StringUtils.hasText(systemPrompt)) {
            return null;
        }
        return systemPrompt.trim();
    }

    private ChatSessionResponse toSessionResponse(ChatSession session) {
        return new ChatSessionResponse(
                session.id(),
                session.title(),
                session.systemPrompt(),
                session.createdAt(),
                session.updatedAt()
        );
    }

    private ChatMessageResponse toMessageResponse(ChatMessage message) {
        return new ChatMessageResponse(
                message.id(),
                message.sessionId(),
                message.role().name(),
                message.content(),
                message.createdAt()
        );
    }
}
