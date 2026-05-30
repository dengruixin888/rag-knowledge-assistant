package com.example.ragknowledgeassistant.chatmanagement.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

/**
 * 提问接口的请求对象。
 */
public record AskChatRequest(
        @NotBlank(message = "提问内容不能为空")
        @Size(max = 4000, message = "提问内容长度不能超过 4000 个字符")
        String message
) {
}
