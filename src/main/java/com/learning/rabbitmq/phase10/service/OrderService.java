package com.learning.rabbitmq.phase10.service;

import com.learning.rabbitmq.phase10.config.Phase10Config;
import com.learning.rabbitmq.phase10.event.OrderEvents.OrderCreated;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

import static com.learning.rabbitmq.common.LogPainter.*;

@Service
public class OrderService {

    private static final Logger log = LoggerFactory.getLogger(OrderService.class);

    private final RabbitTemplate rabbitTemplate;

    public OrderService(RabbitTemplate rabbitTemplate) {
        this.rabbitTemplate = rabbitTemplate;
    }

    public OrderCreated placeOrder(String customerEmail, BigDecimal amount) {
        OrderCreated event = new OrderCreated(
                "ORD-" + UUID.randomUUID().toString().substring(0, 8),
                customerEmail,
                amount,
                Instant.now()
        );

        log.info("{} {}  {}  orderId={} email={} amount={}",
                phase(10), c(BOLD + BLUE, "[Order   ]"), producer(),
                event.orderId(), customerEmail, amount);
        log.info("{} {}  exchange='{}' routingKey='{}'  -> phase10.payment.queue (binding)",
                phase(10), publish(), Phase10Config.EXCHANGE, Phase10Config.KEY_ORDER_CREATED);

        rabbitTemplate.convertAndSend(
                Phase10Config.EXCHANGE,
                Phase10Config.KEY_ORDER_CREATED,
                event
        );

        log.info("{} {}  order.created event published", phase(10), done());
        return event;
    }
}
