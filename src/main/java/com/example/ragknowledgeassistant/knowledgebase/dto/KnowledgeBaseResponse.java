package com.example.ragknowledgeassistant.knowledgebase.dto;

import java.time.LocalDateTime;

/**
 * 这个 DTO 用来作为接口返回值。
 *
 * 当创建、查询、列表接口返回知识库信息时，
 * 返回的就是这个对象。
 */
public record KnowledgeBaseResponse(
        Long id,
        String name,
        String description,
        LocalDateTime createdAt,
        LocalDateTime updatedAt
) {
}
