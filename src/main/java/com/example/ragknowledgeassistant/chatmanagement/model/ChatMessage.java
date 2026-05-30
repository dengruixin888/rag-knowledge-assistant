package com.example.ragknowledgeassistant.chatmanagement.model;

import java.time.LocalDateTime;

/**
 * 这是单条聊天消息对象。
 *
 * 一条消息会记录：
 * - 属于哪个会话
 * - 谁发的
 * - 具体内容
 * - 创建时间
 */
public record ChatMessage(
        Long id,
        Long sessionId,
        ChatMessageRole role,
        String content,
        LocalDateTime createdAt
) {
}
