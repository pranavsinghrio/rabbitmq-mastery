package com.learning.rabbitmq.phase01.consumer;

import com.learning.rabbitmq.phase01.config.Phase01Config;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.amqp.support.AmqpHeaders;
import org.springframework.messaging.handler.annotation.Header;
import org.springframework.messaging.handler.annotation.Payload;
import org.springframework.stereotype.Component;

import java.util.Map;

import static com.learning.rabbitmq.common.LogPainter.*;

@Component
public class BasicConsumer {

    private static final Logger log = LoggerFactory.getLogger(BasicConsumer.class);

    @RabbitListener(queues = Phase01Config.BASIC_QUEUE)
    public void onMessage(@Payload Map<String, Object> payload,
                          @Header(AmqpHeaders.DELIVERY_TAG) long deliveryTag,
                          @Header(name = AmqpHeaders.REDELIVERED, required = false) Boolean redelivered) {
        long t0 = System.currentTimeMillis();
        log.info("{} {}  queue='{}'  deliveryTag={}  redelivered={}",
                phase(1), deliver(), Phase01Config.BASIC_QUEUE, deliveryTag, redelivered);
        log.info("{} {}  decoded as Map<String,Object> -> {}",
                phase(1), handler(), payload);
        log.info("{} {}  messageId={} content='{}'",
                phase(1), process(), payload.get("messageId"), payload.get("content"));
        log.info("{} {}  Spring AMQP auto-acks (acknowledge-mode=auto)  ({} ms)",
                phase(1), ack(), System.currentTimeMillis() - t0);
    }
}
