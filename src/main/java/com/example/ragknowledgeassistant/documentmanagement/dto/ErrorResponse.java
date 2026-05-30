package com.example.ragknowledgeassistant.documentmanagement.dto;

import java.time.LocalDateTime;

/**
 * 这是文档管理模块统一使用的错误返回对象。
 */
public record ErrorResponse(
        String code,
        String message,
        LocalDateTime timestamp
) {
}
