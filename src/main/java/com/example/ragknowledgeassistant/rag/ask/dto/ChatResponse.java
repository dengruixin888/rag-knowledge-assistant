package com.example.ragknowledgeassistant.rag.ask.dto;

import jakarta.validation.Valid;
import lombok.Data;

import java.util.List;

@Valid
@Data
public class ChatResponse {

    private String message;
    private List<RagSourceResponse> sourceList;
    private String originalQuestion;
    private String rewrittenQuestion;
    private String retrievalStrategy;
    private Integer vectorHitCount;
    private Integer keywordHitCount;
    private Integer citedSourceCount;
    private List<Integer> invalidCitationNumbers;
}
