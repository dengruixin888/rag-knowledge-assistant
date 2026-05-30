package com.example.ragknowledgeassistant.documentmanagement.dto;

import java.time.LocalDateTime;

/**
 * 这是文档管理接口统一使用的返回对象。
 *
 * 上传、列表、状态查询、重新向量化都可以返回它。
 */
public record DocumentResponse(
        Long id,
        Long knowledgeBaseId,
        String fileName,
        String contentType,
        Long fileSize,
        String status,
        String statusMessage,
        Integer vectorizationRequestCount,
        LocalDateTime lastVectorizationRequestedAt,
        String lastErrorMessage,
        LocalDateTime createdAt,
        LocalDateTime updatedAt
) {
}
