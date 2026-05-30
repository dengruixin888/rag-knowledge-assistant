package com.example.ragknowledgeassistant.documentmanagement.model;

import java.time.LocalDateTime;

/**
 * 这是文档对象在 Java 里的样子。
 *
 * 它对应数据库中的 knowledge_document 表里的一条记录。
 */
public record KnowledgeDocument(
        Long id,
        Long knowledgeBaseId,
        String originalFileName,
        String storedFileName,
        String contentType,
        Long fileSize,
        String storagePath,
        DocumentStatus status,
        Integer vectorizationRequestCount,
        LocalDateTime lastVectorizationRequestedAt,
        String lastErrorMessage,
        LocalDateTime createdAt,
        LocalDateTime updatedAt
) {
}
