package com.example.ragknowledgeassistant;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableAsync;
import org.springframework.retry.annotation.EnableRetry;

@EnableAsync
@EnableRetry
@SpringBootApplication
public class RagKnowledgeAssistantApplication {

    public static void main(String[] args) {
        SpringApplication.run(RagKnowledgeAssistantApplication.class, args);
    }

}
