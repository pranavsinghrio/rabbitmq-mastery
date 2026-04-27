package com.learning.rabbitmq.phase06.config;

import org.springframework.amqp.core.Binding;
import org.springframework.amqp.core.BindingBuilder;
import org.springframework.amqp.core.Queue;
import org.springframework.amqp.core.QueueBuilder;
import org.springframework.amqp.core.TopicExchange;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class Phase06Config {

    public static final String TOPIC_EXCHANGE = "ecommerce.topic";

    public static final String ORDER_QUEUE   = "phase6.order.queue";
    public static final String PAYMENT_QUEUE = "phase6.payment.queue";
    public static final String AUDIT_QUEUE   = "phase6.audit.queue";

    @Bean
    public TopicExchange ecommerceTopicExchange() {
        return new TopicExchange(TOPIC_EXCHANGE, true, false);
    }

    @Bean public Queue phase6OrderQueue()   { return QueueBuilder.durable(ORDER_QUEUE).build(); }
    @Bean public Queue phase6PaymentQueue() { return QueueBuilder.durable(PAYMENT_QUEUE).build(); }
    @Bean public Queue phase6AuditQueue()   { return QueueBuilder.durable(AUDIT_QUEUE).build(); }

    /** order.# matches order.created, order.paid.success, order.shipped, … */
    @Bean public Binding phase6OrderBinding()   { return BindingBuilder.bind(phase6OrderQueue()).to(ecommerceTopicExchange()).with("order.#"); }

    /** *.payment.* matches order.payment.success but NOT payment.success (wrong number of segments). */
    @Bean public Binding phase6PaymentBinding() { return BindingBuilder.bind(phase6PaymentQueue()).to(ecommerceTopicExchange()).with("*.payment.*"); }

    /** # matches everything — useful for audit / observability sinks. */
    @Bean public Binding phase6AuditBinding()   { return BindingBuilder.bind(phase6AuditQueue()).to(ecommerceTopicExchange()).with("#"); }
}
