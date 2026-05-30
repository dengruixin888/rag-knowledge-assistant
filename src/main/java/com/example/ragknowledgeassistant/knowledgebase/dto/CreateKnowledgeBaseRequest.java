package com.example.ragknowledgeassistant.knowledgebase.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

/**
 * DTO = Data Transfer Object，数据传输对象。
 *
 * 这个 DTO 专门用于接收“创建知识库”接口的请求数据。
 * 它描述的是：前端应该传什么字段过来。
 */
public record CreateKnowledgeBaseRequest(
        /**
         * 知识库名称：
         * - 不能为空
         * - 不能只写空格
         * - 最长 100 个字符
         */
        @NotBlank(message = "知识库名称不能为空")
        @Size(max = 100, message = "知识库名称长度不能超过 100 个字符")
        String name,

        /**
         * 知识库描述：
         * - 可以不传
         * - 如果传了，最长 500 个字符
         */
        @Size(max = 500, message = "知识库描述长度不能超过 500 个字符")
        String description
) {
}
