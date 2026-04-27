package com.learning.rabbitmq.phase10.service;

import com.learning.rabbitmq.phase10.config.Phase10Config;
import com.learning.rabbitmq.phase10.event.OrderEvents.OrderCreated;
import com.learning.rabbitmq.phase10.event.OrderEvents.OrderPaid;
import com.learning.rabbitmq.phase10.event.OrderEvents.OrderPaymentFailed;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

import static com.learning.rabbitmq.common.LogPainter.*;

@Service
public class PaymentService {

    private static final Logger log = LoggerFactory.getLogger(PaymentService.class);
    private static final BigDecimal DECLINE_THRESHOLD = new BigDecimal("1000");

    private final RabbitTemplate rabbitTemplate;

    public PaymentService(RabbitTemplate rabbitTemplate) {
        this.rabbitTemplate = rabbitTemplate;
    }

    @RabbitListener(queues = Phase10Config.PAYMENT_QUEUE)
    public void onOrderCreated(OrderCreated order) {
        log.info("{} {}  {}  queue='{}' orderId={} amount={}",
                phase(10), c(BOLD + GREEN, "[Payment ]"), deliver(),
                Phase10Config.PAYMENT_QUEUE, order.orderId(), order.amount());
        log.info("{} {}  evaluating  decline_threshold={}",
                phase(10), process(), DECLINE_THRESHOLD);

        if (order.amount().compareTo(DECLINE_THRESHOLD) >= 0) {
            OrderPaymentFailed failed = new OrderPaymentFailed(
                    order.orderId(),
                    "Amount exceeds decline threshold of " + DECLINE_THRESHOLD,
                    Instant.now()
            );
            log.warn("{} {}  DECLINED orderId={} reason='{}'",
                    phase(10), fail(), order.orderId(), failed.reason());
            rabbitTemplate.convertAndSend(
                    Phase10Config.EXCHANGE,
                    Phase10Config.KEY_ORDER_PAYMENT_FAILED,
                    failed
            );
            log.info("{} {}  order.payment_failed published -> phase10.notification.queue",
                    phase(10), publish());
            return;
        }

        OrderPaid paid = new OrderPaid(
                order.orderId(),
                "PAY-" + UUID.randomUUID().toString().substring(0, 8),
                Instant.now()
        );
        log.info("{} {}  APPROVED orderId={} paymentRef={}",
                phase(10), ack(), paid.orderId(), paid.paymentRef());
        rabbitTemplate.convertAndSend(
                Phase10Config.EXCHANGE,
                Phase10Config.KEY_ORDER_PAID,
                paid
        );
        log.info("{} {}  order.paid published -> phase10.notification.queue",
                phase(10), publish());
    }
}
