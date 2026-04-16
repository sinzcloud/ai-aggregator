package com.example.ai.config;

import org.springframework.ai.anthropic.AnthropicChatModel;
import org.springframework.ai.anthropic.AnthropicChatOptions;
import org.springframework.ai.anthropic.api.AnthropicApi;
import org.springframework.ai.openai.OpenAiChatModel;
import org.springframework.ai.openai.OpenAiChatOptions;
import org.springframework.ai.openai.api.OpenAiApi;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Primary;

@Configuration
public class MultiModelConfig {

    // ==================== OpenAI ====================
    @Bean
    @Primary
    @ConditionalOnProperty(name = "spring.ai.openai.api-key")
    public OpenAiChatModel openAiChatModel(
            @Value("${spring.ai.openai.api-key}") String apiKey,
            @Value("${spring.ai.openai.base-url}") String baseUrl,
            @Value("${spring.ai.openai.chat.options.model}") String model) {
        OpenAiApi api = new OpenAiApi(baseUrl, apiKey);
        OpenAiChatOptions options = OpenAiChatOptions.builder()
                .model(model)
                .temperature(0.7)
                .maxTokens(1000)
                .build();
        return new OpenAiChatModel(api, options);
    }

    // ==================== DeepSeek ====================
    @Bean(name = "deepSeekChatModel")
    @ConditionalOnProperty(name = "spring.ai.deepseek.api-key")
    public OpenAiChatModel deepSeekChatModel(
            @Value("${spring.ai.deepseek.api-key}") String apiKey,
            @Value("${spring.ai.deepseek.base-url}") String baseUrl,
            @Value("${spring.ai.deepseek.chat.options.model}") String model) {
        OpenAiApi api = new OpenAiApi(baseUrl, apiKey);
        OpenAiChatOptions options = OpenAiChatOptions.builder()
                .model(model)
                .temperature(0.7)
                .maxTokens(1000)
                .build();
        return new OpenAiChatModel(api, options);
    }

    // ==================== Anthropic Claude ====================
    @Bean(name = "anthropicChatModel")
    @ConditionalOnProperty(name = "spring.ai.anthropic.api-key")
    public AnthropicChatModel anthropicChatModel(
            @Value("${spring.ai.anthropic.api-key}") String apiKey,
            @Value("${spring.ai.anthropic.chat.options.model}") String model,
            @Value("${spring.ai.anthropic.chat.options.max-tokens:1000}") Integer maxTokens,
            @Value("${spring.ai.anthropic.chat.options.temperature:0.7}") Double temperature) {
        // 关键修正：创建 AnthropicApi 对象
        AnthropicApi api = new AnthropicApi(apiKey);
        AnthropicChatOptions options = AnthropicChatOptions.builder()
                .model(model)
                .maxTokens(maxTokens)
                .temperature(temperature)
                .build();
        return new AnthropicChatModel(api, options);
    }
}