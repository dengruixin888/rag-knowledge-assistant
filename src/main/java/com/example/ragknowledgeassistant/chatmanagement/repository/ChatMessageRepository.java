package com.example.ragknowledgeassistant.chatmanagement.repository;

import com.example.ragknowledgeassistant.chatmanagement.model.ChatMessage;
import com.example.ragknowledgeassistant.chatmanagement.model.NewChatMessage;

import java.util.List;

/**
 * 消息数据访问层接口。
 */
public interface ChatMessageRepository {

    ChatMessage save(NewChatMessage newChatMessage);

    List<ChatMessage> findBySessionId(Long sessionId);

    List<ChatMessage> findRecentBySessionId(Long sessionId, int limit);
}
