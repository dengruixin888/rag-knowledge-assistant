package com.example.ragknowledgeassistant.chatmanagement.model;

import java.time.LocalDateTime;

/**
 * 这是会话对象。
 *
 * 你可以把它理解成：
 * “一次连续聊天的容器”。
 *
 * 一个会话下面会挂很多条消息。
 */
public record ChatSession(
        Long id,
        String title,
        String systemPrompt,
        LocalDateTime createdAt,
        LocalDateTime updatedAt
) {
}
