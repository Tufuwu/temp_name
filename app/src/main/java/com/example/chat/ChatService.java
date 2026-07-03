package com.example.chat;

import java.util.HashMap;
import java.util.Map;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClient;

@Service
public class ChatService {
    private final WebClient webClient;

    public ChatService(
            WebClient.Builder webClientBuilder,
            @Value("${ai.service.chat-url:http://localhost:8000/chat}") String chatUrl) {
        this.webClient = webClientBuilder
                .baseUrl(chatUrl)
                .build();
    }

    public String chat(ChatRequest request) {
        Map<String, Object> aiRequest = new HashMap<>();
        aiRequest.put("message", request.getMessage());

        putIfPresent(aiRequest, "model", request.getModel());

        String result = webClient.post()
                .bodyValue(aiRequest)
                .retrieve()
                .bodyToMono(String.class)
                .block();


        return result;
    }

    private void putIfPresent(Map<String, Object> request, String key, Object value) {
        if (value != null) {
            request.put(key, value);
        }
    }
}
