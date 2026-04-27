package com.learning.rabbitmq.phase10.service;

import com.learning.rabbitmq.phase10.config.Phase10Config;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.amqp.support.AmqpHeaders;
import org.springframework.messaging.handler.annotation.Header;
import org.springframework.messaging.handler.annotation.Payload;
import org.springframework.stereotype.Service;

import java.util.Map;

import static com.learning.rabbitmq.common.LogPainter.*;

@Service
public class NotificationService {

    private static final Logger log = LoggerFactory.getLogger(NotificationService.class);

    @RabbitListener(queues = Phase10Config.NOTIFICATION_QUEUE)
    public void onEvent(@Payload Map<String, Object> payload,
                        @Header(AmqpHeaders.RECEIVED_ROUTING_KEY) String routingKey) {
        log.info("{} {}  {}  queue='{}'  routingKey='{}'",
                phase(10), c(BOLD + MAGENTA, "[Notify  ]"), deliver(),
                Phase10Config.NOTIFICATION_QUEUE, routingKey);

        switch (routingKey) {
            case Phase10Config.KEY_ORDER_PAID -> log.info(
                    "{} {}  EMAIL OK   Order {} paid (paymentRef={})",
                    phase(10), ack(), payload.get("orderId"), payload.get("paymentRef"));
            case Phase10Config.KEY_ORDER_PAYMENT_FAILED -> log.warn(
                    "{} {}  EMAIL FAIL Order {} payment failed: {}",
                    phase(10), warn(), payload.get("orderId"), payload.get("reason"));
            default -> log.warn("{} {}  unknown routingKey={}", phase(10), warn(), routingKey);
        }
    }
}
