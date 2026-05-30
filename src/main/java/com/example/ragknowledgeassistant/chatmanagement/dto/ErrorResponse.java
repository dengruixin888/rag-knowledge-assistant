package com.example.ragknowledgeassistant.chatmanagement.dto;

import java.time.LocalDateTime;

/**
 * 问答管理模块统一错误返回对象。
 */
public record ErrorResponse(
        String code,
        String message,
        LocalDateTime timestamp
) {
}
