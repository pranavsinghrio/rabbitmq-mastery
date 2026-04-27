package com.learning.rabbitmq.phase09.config;

import org.springframework.amqp.core.Queue;
import org.springframework.amqp.core.QueueBuilder;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class Phase09Config {

    public static final String DURABLE_QUEUE   = "phase9.durable.queue";
    public static final String TRANSIENT_QUEUE = "phase9.transient.queue";

    /** Queue *definition* persists in broker config. */
    @Bean
    public Queue durableQueue() {
        return QueueBuilder.durable(DURABLE_QUEUE).build();
    }

    /** Non-durable queue — disappears on broker restart. Side-by-side for comparison. */
    @Bean
    public Queue transientQueue() {
        return QueueBuilder.nonDurable(TRANSIENT_QUEUE).build();
    }
}
