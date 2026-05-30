package com.example.ragknowledgeassistant.rag.ask.controller;

import com.example.ragknowledgeassistant.rag.ask.dto.ChatResponse;
import com.example.ragknowledgeassistant.rag.ask.dto.RagEvaluationRequest;
import com.example.ragknowledgeassistant.rag.ask.dto.RagEvaluationResponse;
import com.example.ragknowledgeassistant.rag.ask.dto.RagChatRequest;
import com.example.ragknowledgeassistant.rag.ask.service.RagEvaluationService;
import com.example.ragknowledgeassistant.rag.ask.service.RagAskService;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import reactor.core.publisher.Flux;

@RestController
@RequestMapping("/api")
public class RagAskController {

    private final RagAskService ragAskService;
    private final RagEvaluationService ragEvaluationService;

    RagAskController(RagAskService ragAskService, RagEvaluationService ragEvaluationService) {
        this.ragAskService = ragAskService;
        this.ragEvaluationService = ragEvaluationService;
    }

    @PostMapping("/chat")
    public ChatResponse chat(@RequestBody RagChatRequest ragChatRequest){
        return ragAskService.chat(ragChatRequest);
    }

    @PostMapping(value = "/chat/stream", produces = MediaType.TEXT_EVENT_STREAM_VALUE)
    public Flux<String> streamChat(@RequestBody RagChatRequest ragChatRequest) {
        return ragAskService.streamChat(ragChatRequest);
    }

    @PostMapping("/chat/evaluate")
    public RagEvaluationResponse evaluate(@RequestBody RagEvaluationRequest request) {
        return ragEvaluationService.evaluate(request);
    }

}
