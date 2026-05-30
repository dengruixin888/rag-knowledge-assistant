package com.example.ragknowledgeassistant.chatmanagement.exception;

/**
 * 这个异常表示：指定会话不存在。
 */
public class ChatSessionNotFoundException extends RuntimeException {

    public ChatSessionNotFoundException(Long sessionId) {
        super("未找到对应的会话，id=" + sessionId);
    }
}
