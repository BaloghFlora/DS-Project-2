package com.example.demo.config;

import org.springframework.amqp.core.Queue;
import org.springframework.amqp.core.DirectExchange;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class RabbitConfig {

    public static final String INPUT_QUEUE = "sensor.data.queue";
    public static final String REPLICA_EXCHANGE = "monitoring.direct.exchange";

    @Bean
    public Queue inputQueue() {
        return new Queue(INPUT_QUEUE, true);
    }

    @Bean
    public DirectExchange replicaExchange() {
        return new DirectExchange(REPLICA_EXCHANGE);
    }
}