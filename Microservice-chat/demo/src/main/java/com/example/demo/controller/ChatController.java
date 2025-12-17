package com.example.demo.controller;

import com.example.demo.dtos.ChatMessage;
import com.example.demo.service.ChatService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.messaging.handler.annotation.MessageMapping;
import org.springframework.messaging.handler.annotation.SendTo;
import org.springframework.stereotype.Controller;

@Controller
public class ChatController {

    @Autowired
    private ChatService chatService;

    // Endpoint for user messages: /app/sendMessage
    @MessageMapping("/sendMessage")
    @SendTo("/topic/messages") // Broadcasts to all subscribers (Admin + User)
    public ChatMessage sendMessage(ChatMessage message) {
        // 1. Return the user's message immediately (or let the frontend handle the echo)
        // Here we are just acting as a pass-through for the chat room effect
        return message; 
    }

    // Endpoint for automated support: /app/support
    // This is specific to the "Rule-Based" and "AI" requirement
    @MessageMapping("/support")
    @SendTo("/topic/support")
    public ChatMessage handleSupportRequest(ChatMessage message) {
        // Determine response based on Rule or AI
        String responseText = chatService.processMessage(message.getContent());
        
        return new ChatMessage("System", responseText, String.valueOf(System.currentTimeMillis()));
    }
    
    // Requirement 1.1.2: Notification endpoint (e.g., called by Monitoring Service via RabbitMQ or REST)
    // You can add a method here to push "Overconsumption" alerts to /topic/alerts
}