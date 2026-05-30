package com.example.ragknowledgeassistant.rag.Splitter;

import org.springframework.ai.document.Document;
import org.springframework.ai.transformer.splitter.TokenTextSplitter;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class MyTokenTextSplitter implements Splitter {

    @Override
    public List<Document> documentSplitter(List<Document> documents, int chunkSize, int overlap) {
        TokenTextSplitter tokenTextSplitter = TokenTextSplitter.builder()
                .withChunkSize(300)//每个分块的大小，单位是tokens
//                .withMaxNumChunks(5)//最大分块数量，即最多允许切分出几块
                .withKeepSeparator(true)
                .withMinChunkSizeChars(200)
                .withMinChunkLengthToEmbed(10)
                .build();
        List<Document> documents1 = tokenTextSplitter.apply(documents);
        return documents1;
    }

    public List<Document> DocumentSplitter(List<Document> documents) {
        return documentSplitter(documents, 300, 0);
    }
}
