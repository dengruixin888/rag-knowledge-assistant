package com.example.ragknowledgeassistant.knowledgebase.exception;

/**
 * 这个异常表示：要找的知识库不存在。
 *
 * 一般会在这两种情况出现：
 * 1. 按 id 查询时查不到
 * 2. 按 id 删除时找不到目标
 */
public class KnowledgeBaseNotFoundException extends RuntimeException {

    public KnowledgeBaseNotFoundException(Long knowledgeBaseId) {
        super("未找到对应的知识库，id=" + knowledgeBaseId);
    }
}
