package com.example.ragknowledgeassistant.rag.ask.dto;

import lombok.Data;

import java.util.List;

@Data
public class RagEvaluationQuestion {
    private String question;
    private List<String> expectedKeywords;
}
