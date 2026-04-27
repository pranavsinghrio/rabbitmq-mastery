package com.learning.rabbitmq.phase07.consumer;

import com.learning.rabbitmq.phase07.config.Phase07Config;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.amqp.core.Message;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Component;

import static com.learning.rabbitmq.common.LogPainter.*;

@Component
public class DlqInspector {

    private static final Logger log = LoggerFactory.getLogger(DlqInspector.class);

    @RabbitListener(queues = Phase07Config.DLQ)
    public void onDeadLetter(Message message) {
        Object xDeath = message.getMessageProperties().getHeaders().get("x-death");
        log.error("{} {}  queue='{}'  body={}",
                phase(7), dlq(), Phase07Config.DLQ, new String(message.getBody()));
        log.error("{} {}  x-death header = {}", phase(7), trace(), xDeath);
    }
}
