package com.learning.rabbitmq.phase07.config;

import org.springframework.amqp.core.Binding;
import org.springframework.amqp.core.BindingBuilder;
import org.springframework.amqp.core.DirectExchange;
import org.springframework.amqp.core.Queue;
import org.springframework.amqp.core.QueueBuilder;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class Phase07Config {

    public static final String MAIN_QUEUE = "phase7.main.queue";
    public static final String DLX        = "phase7.dlx";
    public static final String DLQ        = "phase7.dlq";
    public static final String DLQ_KEY    = "phase7.dlq.key";

    /** DLX is a regular direct exchange — "DLX" is just a role, not a special type. */
    @Bean
    public DirectExchange deadLetterExchange() {
        return new DirectExchange(DLX, true, false);
    }

    @Bean
    public Queue deadLetterQueue() {
        return QueueBuilder.durable(DLQ).build();
    }

    @Bean
    public Binding dlqBinding() {
        return BindingBuilder.bind(deadLetterQueue()).to(deadLetterExchange()).with(DLQ_KEY);
    }

    /**
     * Main queue with DLX wiring: any rejected (requeue=false) or expired
     * message gets republished to DLX with routing key DLQ_KEY → lands in DLQ.
     */
    @Bean
    public Queue mainQueue() {
        return QueueBuilder.durable(MAIN_QUEUE)
                .withArgument("x-dead-letter-exchange", DLX)
                .withArgument("x-dead-letter-routing-key", DLQ_KEY)
                .build();
    }
}
