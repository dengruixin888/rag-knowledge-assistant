package com.example.ragknowledgeassistant.documentmanagement.model;

import java.time.LocalDateTime;

/**
 * 这个对象专门用于“新建文档记录”。
 *
 * 因为数据库里的完整文档对象包含 id、createdAt、updatedAt，
 * 这些值在插入之前还没有，所以单独拆一个“待创建对象”会更清晰。
 */
public record NewKnowledgeDocument(
        Long knowledgeBaseId,
        String originalFileName,
        String storedFileName,
        String contentType,
        Long fileSize,
        String storagePath,
        DocumentStatus status,
        Integer vectorizationRequestCount,
        LocalDateTime lastVectorizationRequestedAt,
        String lastErrorMessage
) {
}
