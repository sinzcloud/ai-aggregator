package com.example.ai.dto;

public class ChatRequest {
    private String message;
    private String provider;  // 可选，如 "openai", "deepseek"

    public String getMessage() {
        return message;
    }

    public void setMessage(String message) {
        this.message = message;
    }

    public String getProvider() {
        return provider;
    }

    public void setProvider(String provider) {
        this.provider = provider;
    }
}