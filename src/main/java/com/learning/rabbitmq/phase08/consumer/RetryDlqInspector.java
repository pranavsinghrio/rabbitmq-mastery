package com.learning.rabbitmq.phase08.consumer;

import com.learning.rabbitmq.phase08.config.Phase08Config;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.amqp.core.Message;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Component;

import static com.learning.rabbitmq.common.LogPainter.*;

@Component
public class RetryDlqInspector {

    private static final Logger log = LoggerFactory.getLogger(RetryDlqInspector.class);

    @RabbitListener(queues = Phase08Config.RETRY_DLQ)
    public void onDlq(Message message) {
        Object exMessage    = message.getMessageProperties().getHeaders().get("x-exception-message");
        Object origExchange = message.getMessageProperties().getHeaders().get("x-original-exchange");
        Object origKey      = message.getMessageProperties().getHeaders().get("x-original-routingKey");
        log.error("{} {}  retries exhausted  body={}",
                phase(8), dlq(), new String(message.getBody()));
        log.error("{} {}  cause='{}'", phase(8), trace(), exMessage);
        log.error("{} {}  original exchange='{}' routingKey='{}'",
                phase(8), trace(), origExchange, origKey);
    }
}
