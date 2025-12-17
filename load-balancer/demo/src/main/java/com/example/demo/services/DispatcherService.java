package com.example.demo.services;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;


@Service
public class DispatcherService {

    private final RabbitTemplate rabbitTemplate;
    private final ObjectMapper objectMapper;

    @Value("${app.replica.count}")
    private int replicaCount;

    @Value("${app.replica.queue.prefix}")
    private String queuePrefix;

    public DispatcherService(RabbitTemplate rabbitTemplate) {
        this.rabbitTemplate = rabbitTemplate;
        this.objectMapper = new ObjectMapper();
    }

    @RabbitListener(queues = "sensor.data.queue")
    public void dispatch(String message) {
        try {
            // 1. Parse message to get Device ID
            JsonNode node = objectMapper.readTree(message);
            String deviceId = node.get("sensorId").asText(); // Ensure this matches your JSON key

            int replicaIndex = (Math.abs(deviceId.hashCode()) % replicaCount) + 1;
        
            String targetRoutingKey = "monitoring.queue." + replicaIndex;
        
            rabbitTemplate.convertAndSend("monitoring.direct.exchange", targetRoutingKey, message);

        } catch (Exception e) {
            e.printStackTrace();
            System.err.println("Failed to dispatch message: " + message);
        }
    }
}