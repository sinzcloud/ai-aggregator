package com.example.ai.strategy;

import org.springframework.stereotype.Component;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

@Component
public class ChatStrategyContext {

    private final Map<String, ChatStrategy> strategyMap = new ConcurrentHashMap<>();

    // Spring 会自动将所有 ChatStrategy 实现类注入到 List 中
    public ChatStrategyContext(List<ChatStrategy> strategies) {
        for (ChatStrategy strategy : strategies) {
            strategyMap.put(strategy.getProviderName(), strategy);
        }
    }

    public ChatStrategy getStrategy(String provider) {
        ChatStrategy strategy = strategyMap.get(provider);
        if (strategy == null) {
            throw new IllegalArgumentException("Unsupported provider: " + provider);
        }
        return strategy;
    }
}