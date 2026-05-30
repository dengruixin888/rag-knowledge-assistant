package com.example.ragknowledgeassistant.chatmanagement.dto;

import java.time.LocalDateTime;

/**
 * 单条消息的返回对象。
 */
public record ChatMessageResponse(
        Long id,
        Long sessionId,
        String role,
        String content,
        LocalDateTime createdAt
) {
}
