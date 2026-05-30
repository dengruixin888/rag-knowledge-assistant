package com.example.ragknowledgeassistant.rag.ask.query;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;

@Component
public class QueryRewriteService {

    private static final Logger log = LoggerFactory.getLogger(QueryRewriteService.class);

    private final ChatClient chatClient;

    public QueryRewriteService(ChatClient.Builder builder) {
        this.chatClient = builder.build();
    }

    public String rewrite(String question) {
        if (!StringUtils.hasText(question) || question.length() <= 8) {
            return question;
        }

        try {
            String rewritten = chatClient.prompt()
                    .system("""
                            You rewrite user questions for retrieval.
                            Keep the original meaning.
                            Remove polite fillers.
                            Keep key entities, dates, technical terms, and constraints.
                            Return only one rewritten query, no explanation.
                            """)
                    .user(question)
                    .call()
                    .content();
            if (!StringUtils.hasText(rewritten)) {
                return question;
            }
            return rewritten.trim();
        } catch (RuntimeException exception) {
            log.warn("Query rewrite failed, fallback to original question.", exception);
            return question;
        }
    }
}
