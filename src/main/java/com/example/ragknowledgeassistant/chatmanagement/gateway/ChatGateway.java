package com.example.ragknowledgeassistant.chatmanagement.gateway;

import com.example.ragknowledgeassistant.chatmanagement.model.ChatMessage;
import reactor.core.publisher.Flux;

import java.util.List;

/**
 * 这是聊天网关接口。
 *
 * 你可以把它理解成“业务层和大模型之间的中间层”。
 * 业务层不直接依赖具体的 ChatClient 调用细节。
 */
public interface ChatGateway {

    String answer(String systemPrompt, List<ChatMessage> historyMessages, String userMessage);

    Flux<String> streamAnswer(String systemPrompt, List<ChatMessage> historyMessages, String userMessage);
}
