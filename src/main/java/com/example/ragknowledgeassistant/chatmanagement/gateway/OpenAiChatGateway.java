package com.example.ragknowledgeassistant.chatmanagement.gateway;

import com.example.ragknowledgeassistant.chatmanagement.model.ChatMessage;
import com.example.ragknowledgeassistant.chatmanagement.model.ChatMessageRole;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.stereotype.Component;
import reactor.core.publisher.Flux;

import java.util.List;

/**
 * 这是基于 Spring AI ChatClient 的聊天网关实现。
 *
 * 这层只管怎么调用模型，不管会话怎么存库。
 */
@Component
public class OpenAiChatGateway implements ChatGateway {

    private static final String DEFAULT_SYSTEM_PROMPT = "你是一个友好、准确、适合学生使用的 AI 助手。请基于已有对话上下文回答问题，不要虚构事实。";

    private final ChatClient chatClient;

    public OpenAiChatGateway(ChatClient.Builder builder) {
        this.chatClient = builder.build();
    }

    @Override
    public String answer(String systemPrompt, List<ChatMessage> historyMessages, String userMessage) {
        StringBuilder userPrompt = buildUserPrompt(historyMessages, userMessage);
        return chatClient.prompt()
                .system(resolveSystemPrompt(systemPrompt))
                .user(userPrompt.toString())
                .call()
                .content();
    }

    @Override
    public Flux<String> streamAnswer(String systemPrompt, List<ChatMessage> historyMessages, String userMessage) {
        StringBuilder userPrompt = buildUserPrompt(historyMessages, userMessage);
        return chatClient.prompt()
                .system(resolveSystemPrompt(systemPrompt))
                .user(userPrompt.toString())
                .stream()
                .content();
    }

    /**
     * 把历史消息拼成一个简单的上下文文本，
     * 再把这次用户问题拼到最后。
     */
    private StringBuilder buildUserPrompt(List<ChatMessage> historyMessages, String userMessage) {
        StringBuilder prompt = new StringBuilder();
        if (!historyMessages.isEmpty()) {
            prompt.append("以下是历史对话：\n");
            for (ChatMessage historyMessage : historyMessages) {
                String role = historyMessage.role() == ChatMessageRole.USER ? "用户" : "助手";
                prompt.append(role)
                        .append("：")
                        .append(historyMessage.content())
                        .append("\n");
            }
            prompt.append("---\n");
        }
        prompt.append("用户当前问题：").append(userMessage);
        return prompt;
    }

    private String resolveSystemPrompt(String systemPrompt) {
        return systemPrompt == null || systemPrompt.isBlank() ? DEFAULT_SYSTEM_PROMPT : systemPrompt;
    }
}
