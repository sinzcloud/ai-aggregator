package com.example.ai.strategy;

import org.springframework.ai.anthropic.AnthropicChatModel;
import org.springframework.ai.chat.prompt.Prompt;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Component;
import reactor.core.publisher.Flux;

@Component
public class AnthropicChatStrategy implements ChatStrategy {

    private final AnthropicChatModel chatModel;

    public AnthropicChatStrategy(@Qualifier("anthropicChatModel") AnthropicChatModel chatModel) {
        this.chatModel = chatModel;
    }

    @Override
    public String getProviderName() {
        return "anthropic";
    }

    @Override
    public String chat(String message) {
        // 使用 Prompt 包装消息，调用同步接口
        return chatModel.call(new Prompt(message)).getResult().getOutput().getText();
    }

    @Override
    public Flux<String> streamChat(String message) {
        // 调用流式接口，返回 Flux<String>
        return chatModel.stream(new Prompt(message))
                .map(response -> response.getResult().getOutput().getText());
    }
}