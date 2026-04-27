package com.learning.rabbitmq.phase06.consumer;

import com.learning.rabbitmq.phase06.config.Phase06Config;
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
public class EventConsumers {

    private static final Logger log = LoggerFactory.getLogger(EventConsumers.class);

    @RabbitListener(queues = Phase06Config.ORDER_QUEUE)
    public void onOrder(@Payload Map<String, Object> p,
                        @Header(AmqpHeaders.RECEIVED_ROUTING_KEY) String key) {
        log.info("{} {}  {}  queue='{}'  routingKey='{}'  (matched 'order.#')",
                phase(6), deliver(), c(BOLD + CYAN, "ORDER   <-"), Phase06Config.ORDER_QUEUE, key);
        log.info("{} {}  payload={}", phase(6), process(), p);
    }

    @RabbitListener(queues = Phase06Config.PAYMENT_QUEUE)
    public void onPayment(@Payload Map<String, Object> p,
                          @Header(AmqpHeaders.RECEIVED_ROUTING_KEY) String key) {
        log.info("{} {}  {}  queue='{}'  routingKey='{}'  (matched '*.payment.*')",
                phase(6), deliver(), c(BOLD + GREEN, "PAYMENT <-"), Phase06Config.PAYMENT_QUEUE, key);
        log.info("{} {}  payload={}", phase(6), process(), p);
    }

    @RabbitListener(queues = Phase06Config.AUDIT_QUEUE)
    public void onAudit(@Payload Map<String, Object> p,
                        @Header(AmqpHeaders.RECEIVED_ROUTING_KEY) String key) {
        log.info("{} {}  {}  queue='{}'  routingKey='{}'  (matched '#' — catch-all)",
                phase(6), deliver(), c(BOLD + YELLOW, "AUDIT   <-"), Phase06Config.AUDIT_QUEUE, key);
        log.info("{} {}  payload={}", phase(6), process(), p);
    }
}
