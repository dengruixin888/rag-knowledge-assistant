package com.example.ragknowledgeassistant.documentmanagement.exception;

/**
 * 这个异常表示：保存文件或删除文件时出问题了。
 *
 * 也就是“文件系统层面”的异常。
 */
public class DocumentStorageException extends RuntimeException {

    public DocumentStorageException(String message, Throwable cause) {
        super(message, cause);
    }
}
