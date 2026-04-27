package com.learning.rabbitmq.phase07.consumer;

import com.learning.rabbitmq.phase07.config.Phase07Config;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.amqp.AmqpRejectAndDontRequeueException;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.amqp.support.AmqpHeaders;
import org.springframework.messaging.handler.annotation.Header;
import org.springframework.messaging.handler.annotation.Payload;
import org.springframework.stereotype.Component;

import java.util.Map;

import static com.learning.rabbitmq.common.LogPainter.*;

@Component
public class MainConsumer {

    private static final Logger log = LoggerFactory.getLogger(MainConsumer.class);

    @RabbitListener(queues = Phase07Config.MAIN_QUEUE)
    public void onMessage(@Payload Map<String, Object> payload,
                          @Header(AmqpHeaders.DELIVERY_TAG) long tag,
                          @Header(name = AmqpHeaders.REDELIVERED, required = false) Boolean redelivered) {
        log.info("{} {}  queue='{}'  deliveryTag={}  redelivered={}",
                phase(7), deliver(), Phase07Config.MAIN_QUEUE, tag, redelivered);
        log.info("{} {}  content='{}' poison={}",
                phase(7), handler(), payload.get("content"), payload.get("poison"));

        if (Boolean.TRUE.equals(payload.get("poison"))) {
            log.warn("{} {}  poison detected -> throwing AmqpRejectAndDontRequeueException",
                    phase(7), fail());
            log.warn("{} {}  broker will republish to DLX='{}' routingKey='{}'",
                    phase(7), dlq(), Phase07Config.DLX, Phase07Config.DLQ_KEY);
            throw new AmqpRejectAndDontRequeueException("Poison message — sending to DLQ");
        }
        log.info("{} {}  processed normally  content='{}'", phase(7), ack(), payload.get("content"));
    }
}
