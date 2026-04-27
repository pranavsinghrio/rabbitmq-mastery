package com.learning.rabbitmq.phase08.config;

import org.springframework.amqp.core.Binding;
import org.springframework.amqp.core.BindingBuilder;
import org.springframework.amqp.core.DirectExchange;
import org.springframework.amqp.core.Queue;
import org.springframework.amqp.core.QueueBuilder;
import org.springframework.amqp.rabbit.config.RetryInterceptorBuilder;
import org.springframework.amqp.rabbit.config.SimpleRabbitListenerContainerFactory;
import org.springframework.amqp.rabbit.connection.ConnectionFactory;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.amqp.rabbit.retry.RepublishMessageRecoverer;
import org.springframework.amqp.support.converter.MessageConverter;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.retry.interceptor.RetryOperationsInterceptor;

@Configuration
public class Phase08Config {

    public static final String MAIN_QUEUE = "phase8.retry.queue";
    public static final String RETRY_DLX  = "phase8.retry.dlx";
    public static final String RETRY_DLQ  = "phase8.retry.dlq";
    public static final String RETRY_KEY  = "phase8.retry.dead";

    @Bean public Queue retryMainQueue()    { return QueueBuilder.durable(MAIN_QUEUE).build(); }
    @Bean public DirectExchange retryDlx() { return new DirectExchange(RETRY_DLX, true, false); }
    @Bean public Queue retryDlq()          { return QueueBuilder.durable(RETRY_DLQ).build(); }
    @Bean public Binding retryDlqBinding() {
        return BindingBuilder.bind(retryDlq()).to(retryDlx()).with(RETRY_KEY);
    }

    /**
     * Stateless retry interceptor with exponential backoff:
     *   attempt 1 → fail → wait  500 ms
     *   attempt 2 → fail → wait 1000 ms
     *   attempt 3 → fail → recoverer republishes to RETRY_DLX → RETRY_DLQ
     *
     * RepublishMessageRecoverer captures the original exception in headers
     * (x-exception-message, x-exception-stacktrace) — invaluable when triaging DLQ.
     */
    @Bean
    public RetryOperationsInterceptor retryInterceptor(RabbitTemplate rabbitTemplate) {
        RepublishMessageRecoverer recoverer = new RepublishMessageRecoverer(
                rabbitTemplate, RETRY_DLX, RETRY_KEY);

        return RetryInterceptorBuilder.stateless()
                .maxAttempts(3)
                .backOffOptions(500L, 2.0, 5_000L) // initial, multiplier, max
                .recoverer(recoverer)
                .build();
    }

    @Bean
    public SimpleRabbitListenerContainerFactory retryListenerContainerFactory(
            ConnectionFactory connectionFactory,
            MessageConverter messageConverter,
            RetryOperationsInterceptor retryInterceptor) {
        SimpleRabbitListenerContainerFactory factory = new SimpleRabbitListenerContainerFactory();
        factory.setConnectionFactory(connectionFactory);
        factory.setMessageConverter(messageConverter);
        factory.setAdviceChain(retryInterceptor);
        return factory;
    }
}
