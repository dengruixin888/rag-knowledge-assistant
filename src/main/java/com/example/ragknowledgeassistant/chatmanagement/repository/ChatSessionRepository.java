package com.example.ragknowledgeassistant.chatmanagement.repository;

import com.example.ragknowledgeassistant.chatmanagement.model.ChatSession;

import java.util.Optional;

/**
 * 会话数据访问层接口。
 */
public interface ChatSessionRepository {

    ChatSession save(String title, String systemPrompt);

    Optional<ChatSession> findById(Long sessionId);

    ChatSession updateTimestamp(Long sessionId);
}
