package com.example.ai.strategy;

import org.springframework.ai.openai.OpenAiChatModel;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Component;
import reactor.core.publisher.Flux;

@Component
public class DeepSeekChatStrategy implements ChatStrategy {

    private final OpenAiChatModel deepSeekChatModel;

    // 注意：通过 @Qualifier 区分同类型的 Bean
    public DeepSeekChatStrategy(@Qualifier("deepSeekChatModel") OpenAiChatModel deepSeekChatModel) {
        this.deepSeekChatModel = deepSeekChatModel;
    }

    @Override
    public String getProviderName() {
        return "deepseek";
    }

    @Override
    public String chat(String message) {
        return deepSeekChatModel.call(message);
    }

    @Override
    public Flux<String> streamChat(String message) {
        return deepSeekChatModel.stream(message);
    }
}