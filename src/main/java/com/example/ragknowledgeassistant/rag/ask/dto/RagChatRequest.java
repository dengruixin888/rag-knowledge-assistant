package com.example.ragknowledgeassistant.rag.ask.dto;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class RagChatRequest {

    @NotBlank(message = "问题不能为空")
    private String question;

    @NotBlank(message = "知识库未选择")
    private String kdId;

    private String conversationId;

    private String fileType;

    @Min(value = 3, message = "相似片段数量不能小于 3")
    @Max(value = 8, message = "相似片段数量不能大于 8")
    @NotNull(message = "相似片段数量不能为空")
    private Integer topK;

    @Min(value = 0, message = "相似度阈值不能小于 0")
    @Max(value = 1, message = "相似度阈值不能大于 1")
    @NotNull(message = "相似度阈值不能为空")
    private Double similarityThreshold;

    @NotNull(message = "流式选项不能为空")
    private Boolean stream;

    private Boolean enableQueryRewrite = true;
}
