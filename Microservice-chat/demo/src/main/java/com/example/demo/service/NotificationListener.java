package com.example.demo.service;

import com.example.demo.dtos.ChatMessage;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.stereotype.Service;

@Service
public class NotificationListener {

    @Autowired
    private SimpMessagingTemplate messagingTemplate;

    @RabbitListener(queues = "notification.queue")
    public void handleNotification(String alertMessage) {
        System.out.println("Received Notification: " + alertMessage);

        // Create a ChatMessage object for the frontend
        ChatMessage message = new ChatMessage(
            "System", 
            alertMessage, 
            String.valueOf(System.currentTimeMillis())
        );

        // Push to the public messages topic (or a dedicated /topic/alerts)
        // Using /topic/messages ensures it appears in the chat window immediately
        messagingTemplate.convertAndSend("/topic/messages", message);
    }
}