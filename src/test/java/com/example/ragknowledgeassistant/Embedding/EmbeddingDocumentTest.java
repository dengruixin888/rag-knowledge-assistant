package com.example.ragknowledgeassistant.Embedding;

import com.example.ragknowledgeassistant.rag.Cleaner.Cleaner;
import com.example.ragknowledgeassistant.rag.Parser.ParserFactory;
import com.example.ragknowledgeassistant.rag.Splitter.CustomSplitter;
import com.example.ragknowledgeassistant.rag.Store.RagVectorStore;
import org.junit.jupiter.api.Disabled;
import org.junit.jupiter.api.Test;
import org.springframework.ai.document.Document;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.core.io.ClassPathResource;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.io.InputStream;
import java.util.List;
import java.util.UUID;

@SpringBootTest
@Disabled("Manual integration test: requires local document file, embedding API, and pgvector.")
class EmbeddingDocumentTest {

    @Autowired
    private CustomSplitter customSplitter;
    @Autowired
    private ParserFactory parserFactory;
    @Autowired
    private RagVectorStore ragVectorStore;
    @Autowired
    @Qualifier("pdfDocumentCleaner")
    private Cleaner customcleaner;
    @Test
    void release() throws IOException {
        ClassPathResource resource = new ClassPathResource("static/邓瑞鑫-Java开发实习生-2027届.pdf");
        InputStream inputStream = resource.getInputStream();
        MultipartFile multipartFile = new MockMultipartFile(
                "file",
                resource.getFilename(),
                "application/octet-stream",
                inputStream

        );
        List<Document> documents = parserFactory.documents(multipartFile,1L, UUID.randomUUID().toString());
        List<Document> documents1 = customcleaner.cleaner(documents);
        List<Document> documents2 = customSplitter.DocumentSplitter(documents1,800,150);
        ragVectorStore.add(documents2);
//        for(Document document:documents2){
//            System.out.printf(document.getText());
//            System.out.printf(document.getMetadata().toString());
//        }
    }
}
