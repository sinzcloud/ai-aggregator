package com.example.ai.strategy;

import reactor.core.publisher.Flux;

public interface ChatStrategy {
    String getProviderName();           // 平台标识：openai / deepseek / anthropic
    String chat(String message);        // 同步调用
    Flux<String> streamChat(String message); // 流式调用
}