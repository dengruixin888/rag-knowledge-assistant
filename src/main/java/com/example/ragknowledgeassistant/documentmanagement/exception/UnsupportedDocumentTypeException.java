package com.example.ragknowledgeassistant.documentmanagement.exception;

/**
 * 这个异常表示：上传的文件类型不在允许范围内。
 */
public class UnsupportedDocumentTypeException extends RuntimeException {

    public UnsupportedDocumentTypeException(String fileName) {
        super("暂不支持该文件类型: " + fileName);
    }
}
