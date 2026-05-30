package com.example.ragknowledgeassistant.documentmanagement.exception;

/**
 * 这个异常表示：指定的文档不存在。
 */
public class DocumentNotFoundException extends RuntimeException {

    public DocumentNotFoundException(Long documentId) {
        super("未找到对应的文档，id=" + documentId);
    }
}
