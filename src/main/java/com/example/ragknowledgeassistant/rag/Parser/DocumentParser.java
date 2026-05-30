package com.example.ragknowledgeassistant.rag.Parser;

import org.springframework.ai.document.Document;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.List;

public interface DocumentParser {
    Boolean isType(MultipartFile file);

    List<Document> parser(MultipartFile file, Long kbId, String fileId) throws IOException;
}
