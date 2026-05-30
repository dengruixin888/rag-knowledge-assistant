package com.example.ragknowledgeassistant.knowledgebase.exception;

/**
 * 这个异常表示：知识库下面还有文档，暂时不能删除。
 */
public class KnowledgeBaseHasDocumentsException extends RuntimeException {

    public KnowledgeBaseHasDocumentsException(Long knowledgeBaseId) {
        super("知识库下还有文档，请先删除文档后再删除知识库，knowledgeBaseId=" + knowledgeBaseId);
    }
}
