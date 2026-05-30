package com.example.ragknowledgeassistant.rag.ask.dto;

import lombok.Data;

import java.util.List;

@Data
public class RagEvaluationResponse {
    private Integer total;
    private Integer hitCount;
    private Double hitRate;
    private Double averageRetrievedCount;
    private Double averageElapsedMs;
    private Long totalElapsedMs;
    private List<RagEvaluationItemResponse> items;
}
