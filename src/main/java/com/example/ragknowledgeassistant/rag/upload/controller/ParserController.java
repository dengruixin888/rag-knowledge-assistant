package com.example.ragknowledgeassistant.rag.upload.controller;

import com.example.ragknowledgeassistant.rag.Parser.ParserFactory;
import com.example.ragknowledgeassistant.rag.Store.RagVectorStore;
import com.example.ragknowledgeassistant.rag.Cleaner.Cleaner;
import com.example.ragknowledgeassistant.rag.Splitter.Splitter;
import lombok.extern.slf4j.Slf4j;
import org.springframework.ai.document.Document;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

@Slf4j
@RestController
@RequestMapping("/parser")
public class ParserController {
    private final ParserFactory parserFactory;
    private final Cleaner cleaner;
    private final Splitter splitter;
    private final RagVectorStore ragVectorStore;

    public ParserController(
            ParserFactory parserFactory,
            @Qualifier("pdfDocumentCleaner") Cleaner cleaner,
            @Qualifier("customSplitter") Splitter splitter,
            RagVectorStore ragVectorStore
    ){
        this.parserFactory = parserFactory;
        this.cleaner = cleaner;
        this.splitter = splitter;
        this.ragVectorStore = ragVectorStore;
    }

    @PostMapping("/upload")
    public void upload(@RequestParam MultipartFile file, Long kbId, String documentId) throws Exception {

        List<Document> documentList = parserFactory.documents(file,kbId,documentId);
        List<Document> cleanedDocuments = cleaner.cleaner(documentList);
        List<Document> chunks = splitter.documentSplitter(cleanedDocuments, 800, 150);
        ragVectorStore.add(chunks);
    }
}
