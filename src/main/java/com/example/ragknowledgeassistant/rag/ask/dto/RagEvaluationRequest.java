package com.example.ragknowledgeassistant.rag.ask.dto;

import lombok.Data;

import java.util.List;

@Data
public class RagEvaluationRequest {
    private String kdId;
    private String fileType = "pdf";
    private Integer topK = 5;
    private Double similarityThreshold = 0.7;
    private List<RagEvaluationQuestion> questions;
}
