package com.example.ragknowledgeassistant.rag.ask.dto;

import lombok.Data;

@Data
public class RagSourceResponse {

    private Integer serialNumber;
    private String fileName;
    private String pageNumber;
    private String chunkIndex;
    private String context;
    private Boolean cited = false;
    private Double rerankScore;
    private String retrievalChannel;
}
