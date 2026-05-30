package com.example.ragknowledgeassistant.documentmanagement.repository;

import com.example.ragknowledgeassistant.documentmanagement.model.DocumentStatus;
import com.example.ragknowledgeassistant.documentmanagement.model.KnowledgeDocument;
import com.example.ragknowledgeassistant.documentmanagement.model.NewKnowledgeDocument;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

/**
 * 这是文档数据访问层接口。
 *
 * 它定义了“文档模块需要哪些数据库能力”。
 */
public interface KnowledgeDocumentRepository {

    KnowledgeDocument save(NewKnowledgeDocument newKnowledgeDocument);

    Optional<KnowledgeDocument> findById(Long documentId);

    List<KnowledgeDocument> findByKnowledgeBaseId(Long knowledgeBaseId, String keyword, DocumentStatus status);

    boolean deleteById(Long documentId);

    KnowledgeDocument updateVectorizationRequest(
            Long documentId,
            DocumentStatus status,
            Integer vectorizationRequestCount,
            LocalDateTime lastVectorizationRequestedAt,
            String lastErrorMessage
    );

    long countByKnowledgeBaseId(Long knowledgeBaseId);
}
