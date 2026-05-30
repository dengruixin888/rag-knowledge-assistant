package com.example.ragknowledgeassistant.rag.ask.dto;

import lombok.Data;

import java.util.List;

@Data
public class RagEvaluationItemResponse {
    private String question;
    private Boolean hit;
    private Integer retrievedCount;
    private Integer vectorHitCount;
    private Integer keywordHitCount;
    private String rewrittenQuestion;
    private String retrievalStrategy;
    private Long elapsedMs;
    private List<RagSourceResponse> sources;
}
