package com.example.ai.controller;

import com.example.ai.dto.ChatRequest;
import com.example.ai.strategy.ChatStrategyContext;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.*;
import reactor.core.publisher.Flux;

@RestController
@RequestMapping("/api/chat")
public class ChatController {

    private final ChatStrategyContext strategyContext;
    private final String defaultProvider;

    public ChatController(ChatStrategyContext strategyContext,
                          @Value("${ai.default-provider:openai}") String defaultProvider) {
        this.strategyContext = strategyContext;
        this.defaultProvider = defaultProvider;
    }

    @GetMapping("/sync")
    public String syncChat(@RequestParam String message,
                           @RequestParam(required = false) String provider) {
        String useProvider = (provider != null) ? provider : defaultProvider;
        return strategyContext.getStrategy(useProvider).chat(message);
    }

    @PostMapping("/sync")
    public String syncChatPost(@RequestBody ChatRequest request) {
        String useProvider = (request.getProvider() != null) ? request.getProvider() : defaultProvider;
        return strategyContext.getStrategy(useProvider).chat(request.getMessage());
    }

    @GetMapping(value = "/stream", produces = MediaType.TEXT_EVENT_STREAM_VALUE)
    public Flux<String> streamChat(@RequestParam String message,
                                   @RequestParam(required = false) String provider) {
        String useProvider = (provider != null) ? provider : defaultProvider;
        return strategyContext.getStrategy(useProvider).streamChat(message);
    }
}