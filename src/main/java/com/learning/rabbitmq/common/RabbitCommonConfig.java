package com.learning.rabbitmq.common;

import org.springframework.amqp.rabbit.connection.ConnectionFactory;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.amqp.support.converter.Jackson2JsonMessageConverter;
import org.springframework.amqp.support.converter.MessageConverter;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * Beans that are shared across every phase. Phase-specific configs only
 * declare queues / exchanges / bindings — never RabbitTemplate, to avoid
 * duplicate-bean conflicts.
 */
@Configuration
public class RabbitCommonConfig {

    @Bean
    public MessageConverter jsonMessageConverter() {
        return new Jackson2JsonMessageConverter();
    }

    @Bean
    public RabbitTemplate rabbitTemplate(ConnectionFactory connectionFactory,
                                         MessageConverter messageConverter) {
        RabbitTemplate template = new RabbitTemplate(connectionFactory);
        template.setMessageConverter(messageConverter);
        // mandatory=true makes the broker return unroutable messages (paired with
        // publisher-returns: true in application.yml). Useful for diagnosing typos
        // in routing keys during the exchange-based phases.
        template.setMandatory(true);
        return template;
    }
}
