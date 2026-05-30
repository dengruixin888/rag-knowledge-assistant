package com.example.ragknowledgeassistant.chatmanagement.dto;

import jakarta.validation.constraints.Size;

/**
 * 创建会话接口的请求对象。
 */
public record CreateChatSessionRequest(
        @Size(max = 100, message = "会话标题长度不能超过 100 个字符")
        String title,

        @Size(max = 2000, message = "系统提示词长度不能超过 2000 个字符")
        String systemPrompt
) {
}
