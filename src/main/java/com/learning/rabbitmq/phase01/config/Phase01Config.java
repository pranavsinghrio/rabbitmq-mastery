package com.learning.rabbitmq.phase01.config;

import org.springframework.amqp.core.Queue;
import org.springframework.amqp.core.QueueBuilder;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class Phase01Config {

    /** Public name of the queue — referenced by both producer and consumer. */
    public static final String BASIC_QUEUE = "phase1.basic.queue";

    /**
     * Durable queue: the queue *definition* survives broker restart. Message
     * persistence (per-message persistent flag) is a separate concern, covered
     * in Phase 9.
     */
    @Bean
    public Queue basicQueue() {
        return QueueBuilder.durable(BASIC_QUEUE).build();
    }
}
