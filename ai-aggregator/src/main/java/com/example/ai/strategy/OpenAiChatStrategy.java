package com.example.ai.strategy;

import org.springframework.ai.openai.OpenAiChatModel;
import org.springframework.stereotype.Component;
import reactor.core.publisher.Flux;

@Component
public class OpenAiChatStrategy implements ChatStrategy {

    private final OpenAiChatModel chatModel;

    public OpenAiChatStrategy(OpenAiChatModel openAiChatModel) {
        this.chatModel = openAiChatModel;
    }

    @Override
    public String getProviderName() {
        return "openai";
    }

    @Override
    public String chat(String message) {
        return chatModel.call(message);
    }

    @Override
    public Flux<String> streamChat(String message) {
        return chatModel.stream(message);
    }
}