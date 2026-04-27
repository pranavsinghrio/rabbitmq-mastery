package com.learning.rabbitmq.phase05.config;

import org.springframework.amqp.core.Binding;
import org.springframework.amqp.core.BindingBuilder;
import org.springframework.amqp.core.DirectExchange;
import org.springframework.amqp.core.Queue;
import org.springframework.amqp.core.QueueBuilder;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class Phase05Config {

    public static final String DIRECT_EXCHANGE = "logs.direct";

    public static final String INFO_QUEUE  = "phase5.info.queue";
    public static final String WARN_QUEUE  = "phase5.warn.queue";
    public static final String ERROR_QUEUE = "phase5.error.queue";

    public static final String KEY_INFO  = "info";
    public static final String KEY_WARN  = "warning";
    public static final String KEY_ERROR = "error";

    @Bean
    public DirectExchange logsDirectExchange() {
        return new DirectExchange(DIRECT_EXCHANGE, true, false);
    }

    @Bean public Queue infoQueue()  { return QueueBuilder.durable(INFO_QUEUE).build(); }
    @Bean public Queue warnQueue()  { return QueueBuilder.durable(WARN_QUEUE).build(); }
    @Bean public Queue errorQueue() { return QueueBuilder.durable(ERROR_QUEUE).build(); }

    // Internal method calls inside a @Configuration class return singletons (CGLIB-proxied),
    // so we don't risk autowire ambiguity when multiple DirectExchange beans exist.
    @Bean public Binding infoBinding()  { return BindingBuilder.bind(infoQueue()).to(logsDirectExchange()).with(KEY_INFO); }
    @Bean public Binding warnBinding()  { return BindingBuilder.bind(warnQueue()).to(logsDirectExchange()).with(KEY_WARN); }
    @Bean public Binding errorBinding() { return BindingBuilder.bind(errorQueue()).to(logsDirectExchange()).with(KEY_ERROR); }
}
