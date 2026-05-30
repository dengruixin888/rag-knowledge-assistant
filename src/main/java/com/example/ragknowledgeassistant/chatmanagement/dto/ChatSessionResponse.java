package com.example.ragknowledgeassistant.chatmanagement.dto;

import java.time.LocalDateTime;

/**
 * 会话接口统一返回对象。
 */
public record ChatSessionResponse(
        Long id,
        String title,
        String systemPrompt,
        LocalDateTime createdAt,
        LocalDateTime updatedAt
) {
}
