package com.example.ragknowledgeassistant.knowledgebase.exception;

/**
 * 这个异常表示：准备创建的知识库名称已经存在。
 *
 * 也就是说，系统不允许创建两个重名知识库。
 */
public class DuplicateKnowledgeBaseException extends RuntimeException {

    public DuplicateKnowledgeBaseException(String name) {
        super("知识库名称已存在: " + name);
    }
}
