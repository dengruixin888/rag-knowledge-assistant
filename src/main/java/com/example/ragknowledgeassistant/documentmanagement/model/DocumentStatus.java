package com.example.ragknowledgeassistant.documentmanagement.model;

/**
 * 这是文档状态枚举。
 *
 * 你可以把它理解成：
 * “一个文档当前走到哪一步了”。
 *
 * 这次我们只实现管理能力，不实现真正的向量化逻辑，
 * 但先把状态字段设计好，方便你后面自己接 RAG。
 */
public enum DocumentStatus {
    /**
     * 文档已经上传成功，等待后续向量化。
     */
    PENDING_VECTORIZATION,

    /**
     * 文档正在解析、切分、向量化和入库。
     */
    PROCESSING_VECTORIZATION,

    /**
     * 文档已经完成向量化。
     * 这个状态先预留给你后面自己接入 RAG 流程使用。
     */
    VECTORIZED,

    /**
     * 文档向量化失败。
     * 这个状态也先预留出来。
     */
    VECTORIZATION_FAILED
}
