package com.example.ragknowledgeassistant.rag.ask.prompt;

import org.springframework.ai.chat.client.ChatClient;
import org.springframework.stereotype.Component;
import reactor.core.publisher.Flux;

@Component
public class RagAnswerer {

    private static final String SYSTEM_PROMPT = """
            你是一个严谨的知识库问答助手。

            回答规则：
            1. 只能根据给定上下文回答问题。
            2. 如果上下文中没有答案，回答“根据已知资料无法回答”。
            3. 不要编造上下文中不存在的信息。
            4. 回答要简洁、准确。
            5. 每个关键结论后必须标注引用编号，例如 [0]、[1]。
            6. 引用编号只能来自上下文中已有的编号，不能创造不存在的编号。
            """;

    public String builder(ChatClient chatClient, String context, String user) {
        return chatClient.prompt()
                .system(SYSTEM_PROMPT)
                .user(buildUserPrompt(context, user))
                .call()
                .content();
    }

    public Flux<String> stream(ChatClient chatClient, String context, String user) {
        return chatClient.prompt()
                .system(SYSTEM_PROMPT)
                .user(buildUserPrompt(context, user))
                .stream()
                .content();
    }

    private String buildUserPrompt(String context, String user) {
        return String.format(
                """
                上下文：
                %s

                ---
                用户问题：
                %s
                """,
                context, user);
    }
}
