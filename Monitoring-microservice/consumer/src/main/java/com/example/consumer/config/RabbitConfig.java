package com.example.consumer.config;

import org.springframework.amqp.core.*;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class RabbitConfig {

    // Value injected from application.properties: "monitoring.queue.1", "monitoring.queue.2", etc.
    @Value("${app.queue.name}")
    private String myReplicaQueueName;

    public static final String MONITORING_EXCHANGE = "monitoring.direct.exchange";

    @Bean
    public Queue sensorDataQueue() {
        return new Queue(myReplicaQueueName, true);
    }

    @Bean
    public DirectExchange monitoringExchange() {
        return new DirectExchange(MONITORING_EXCHANGE);
    }

    @Bean
    public Binding monitoringBinding(Queue sensorDataQueue, DirectExchange monitoringExchange) {
        // Bind this replica's unique queue to the exchange
        return BindingBuilder.bind(sensorDataQueue)
                .to(monitoringExchange)
                .with(myReplicaQueueName);
    }

    
    public static final String SYNC_EXCHANGE = "sync.exchange";
    public static final String DEVICE_SYNC_QUEUE = "device.sync.monitoring.queue"; 

    @Bean
    public FanoutExchange syncExchange() {
        return new FanoutExchange(SYNC_EXCHANGE, true, false);
    }

    @Bean
    public Queue deviceSyncQueue() {
        return new Queue(DEVICE_SYNC_QUEUE, true);
    }

    @Bean
    public Binding deviceSyncBinding(Queue deviceSyncQueue, FanoutExchange syncExchange) {
        return BindingBuilder.bind(deviceSyncQueue).to(syncExchange);
    }

    // --- 4. NOTIFICATIONS (KEPT AS IS) ---
    
    @Bean
    public Queue notificationQueue() {
        return new Queue("notification.queue", true);
    }
}