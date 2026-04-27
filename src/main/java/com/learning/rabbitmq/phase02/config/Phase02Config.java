package com.learning.rabbitmq.phase02.config;

import org.springframework.amqp.core.Queue;
import org.springframework.amqp.core.QueueBuilder;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class Phase02Config {

    public static final String SHARED_QUEUE = "phase2.shared.queue";

    @Bean
    public Queue sharedQueue() {
        return QueueBuilder.durable(SHARED_QUEUE).build();
    }
}
