package com.example.ragknowledgeassistant.Controller;

import com.example.ragknowledgeassistant.rag.upload.controller.ParserController;
import org.junit.jupiter.api.Disabled;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.data.cassandra.DataCassandraTest;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.web.multipart.MultipartFile;

import java.io.FileInputStream;
import java.io.FileNotFoundException;
import java.io.IOException;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
@Disabled("Manual integration test: requires local document file, embedding API, and pgvector.")
class ParserControllerTest {
    @Autowired
    private ParserController parserController;

    @Test
    void upload() throws Exception {
        MultipartFile file = new MockMultipartFile(
                "file",
                "test.pdf",
                "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet",
                new FileInputStream("src/main/resources/static/邓瑞鑫-Java开发实习生-2027届.pdf")
        );
        parserController.upload(file,1L, UUID.randomUUID().toString());
    }
}
