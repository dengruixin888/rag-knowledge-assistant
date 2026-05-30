package com.example.ragknowledgeassistant.chatmanagement.dto;

/**
 * 普通提问接口的返回对象。
 *
 * 里面会同时带回：
 * - 用户刚发出的消息
 * - 助手回复的消息
 */
public record ChatAnswerResponse(
        ChatMessageResponse userMessage,
        ChatMessageResponse assistantMessage
) {
}
