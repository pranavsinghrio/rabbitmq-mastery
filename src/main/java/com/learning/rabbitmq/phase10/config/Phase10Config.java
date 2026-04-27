package com.learning.rabbitmq.phase10.config;

import org.springframework.amqp.core.Binding;
import org.springframework.amqp.core.BindingBuilder;
import org.springframework.amqp.core.Queue;
import org.springframework.amqp.core.QueueBuilder;
import org.springframework.amqp.core.TopicExchange;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class Phase10Config {

    public static final String EXCHANGE = "ecommerce.events";

    public static final String PAYMENT_QUEUE      = "phase10.payment.queue";
    public static final String NOTIFICATION_QUEUE = "phase10.notification.queue";

    public static final String KEY_ORDER_CREATED        = "order.created";
    public static final String KEY_ORDER_PAID           = "order.paid";
    public static final String KEY_ORDER_PAYMENT_FAILED = "order.payment_failed";

    @Bean
    public TopicExchange phase10EcommerceExchange() {
        return new TopicExchange(EXCHANGE, true, false);
    }

    @Bean public Queue phase10PaymentQueue()      { return QueueBuilder.durable(PAYMENT_QUEUE).build(); }
    @Bean public Queue phase10NotificationQueue() { return QueueBuilder.durable(NOTIFICATION_QUEUE).build(); }

    /** Payment service only cares about new orders. */
    @Bean
    public Binding phase10PaymentBinding() {
        return BindingBuilder.bind(phase10PaymentQueue()).to(phase10EcommerceExchange()).with(KEY_ORDER_CREATED);
    }

    /** Notification service listens to anything that the customer should hear about. */
    @Bean
    public Binding phase10NotificationPaidBinding() {
        return BindingBuilder.bind(phase10NotificationQueue()).to(phase10EcommerceExchange()).with(KEY_ORDER_PAID);
    }

    @Bean
    public Binding phase10NotificationFailedBinding() {
        return BindingBuilder.bind(phase10NotificationQueue()).to(phase10EcommerceExchange()).with(KEY_ORDER_PAYMENT_FAILED);
    }
}
