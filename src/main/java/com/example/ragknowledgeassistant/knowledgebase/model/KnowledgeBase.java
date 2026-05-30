package com.example.ragknowledgeassistant.knowledgebase.model;

import java.time.LocalDateTime;

/**
 * 这是知识库对象在 Java 里的样子。
 *
 * 你可以把它理解成：
 * “数据库表 knowledge_base 中一条记录对应的 Java 对象”。
 */
public record KnowledgeBase(
        Long id,
        String name,
        String description,
        LocalDateTime createdAt,
        LocalDateTime updatedAt
) {
}
