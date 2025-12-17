package com.example.demo.service;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
public class ChatService {

    @Value("${groq.api.key}")
    private String groqApiKey;

    @Value("${groq.api.url}")
    private String groqApiUrl;

    @Value("${groq.model}")
    private String groqModel;

    private final Map<String, String> rules;
    private final RestTemplate restTemplate;
    private final ObjectMapper objectMapper;

    public ChatService() {
        this.restTemplate = new RestTemplate();
        this.objectMapper = new ObjectMapper();
        
        // 1. Initialize Rule-Based System
        this.rules = new HashMap<>();
        rules.put("hello", "Hello! How can I help you with your energy consumption?");
        rules.put("price", "The current energy price is 0.50 EUR/kWh.");
        rules.put("contact", "You can contact support at support@energy-system.com.");
        rules.put("help", "I can help you monitor your device energy usage. Ask me about 'price', 'limit', or 'devices'.");
        rules.put("limit", "The default power limit for devices is 2000W.");
        // Add more rules as needed...
    }

    public String processMessage(String userMessage) {
        if (userMessage == null || userMessage.trim().isEmpty()) {
            return "Please provide a valid message.";
        }

        String lowerCaseMsg = userMessage.toLowerCase();

        // 2. Rule-Based Check
        for (Map.Entry<String, String> entry : rules.entrySet()) {
            if (lowerCaseMsg.contains(entry.getKey())) {
                return entry.getValue();
            }
        }

        // 3. Fallback to Groq AI
        return callGroqApi(userMessage);
    }

    private String callGroqApi(String text) {
        try {
            // Prepare Headers
            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_JSON);
            headers.set("Authorization", "Bearer " + groqApiKey);

            // Prepare Body (OpenAI/Groq Standard Format)
            Map<String, Object> requestBody = new HashMap<>();
            requestBody.put("model", groqModel);
            requestBody.put("temperature", 0.7);

            // Messages Array
            List<Map<String, String>> messages = new ArrayList<>();
            
            // System Prompt
            Map<String, String> systemMessage = new HashMap<>();
            systemMessage.put("role", "system");
            systemMessage.put("content", "You are a helpful energy management assistant. Keep your answers concise.");
            messages.add(systemMessage);

            // User Message
            Map<String, String> userMessage = new HashMap<>();
            userMessage.put("role", "user");
            userMessage.put("content", text);
            messages.add(userMessage);

            requestBody.put("messages", messages);

            // Execute Request
            HttpEntity<Map<String, Object>> entity = new HttpEntity<>(requestBody, headers);
            ResponseEntity<String> response = restTemplate.postForEntity(groqApiUrl, entity, String.class);

            // Parse Response
            JsonNode root = objectMapper.readTree(response.getBody());
            if (root.has("choices") && root.get("choices").size() > 0) {
                return root.path("choices").get(0)
                           .path("message")
                           .path("content").asText();
            } else {
                return "I received an empty response from the AI.";
            }

        } catch (Exception e) {
            e.printStackTrace();
            System.err.println("Groq API Error: " + e.getMessage());
            return "I'm having trouble connecting to the AI service right now. Please try again later.";
        }
    }
}