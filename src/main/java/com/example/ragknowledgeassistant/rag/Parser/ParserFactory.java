package com.example.ragknowledgeassistant.rag.Parser;

import org.springframework.ai.document.Document;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.List;

@Service
public class ParserFactory {
    private final List<DocumentParser> documentParserList;
    private final TikaParser tikaParser;
    
    ParserFactory(List<DocumentParser> documentParserList, TikaParser tikaParser){
        this.documentParserList = documentParserList;
        this.tikaParser = tikaParser;
    }
    public List<Document> documents(MultipartFile file, Long kbId, String fileId) throws IOException {
        List<Document>documents;
        for (DocumentParser documentParser:documentParserList){
            if (documentParser instanceof TikaParser) {
                continue;
            }
            if(documentParser.isType(file)){
                documents = documentParser.parser(file, kbId, fileId);
                return documents;
            }
        }
        documents = tikaParser.parser(file, kbId, fileId);
        return documents;
    }
}
