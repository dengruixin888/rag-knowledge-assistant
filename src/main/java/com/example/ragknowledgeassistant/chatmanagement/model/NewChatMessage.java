package com.example.ragknowledgeassistant.chatmanagement.model;

/**
 * 这个对象用于“准备创建一条新消息”。
 *
 * 因为真正写入数据库之前，id 和 createdAt 还没有，所以单独拆出来更清晰。
 */
public record NewChatMessage(
        Long sessionId,
        ChatMessageRole role,
        String content
) {
}
