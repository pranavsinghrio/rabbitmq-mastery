package com.learning.rabbitmq.phase08.consumer;

import com.learning.rabbitmq.phase08.config.Phase08Config;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.amqp.support.AmqpHeaders;
import org.springframework.messaging.handler.annotation.Header;
import org.springframework.messaging.handler.annotation.Payload;
import org.springframework.stereotype.Component;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicInteger;

import static com.learning.rabbitmq.common.LogPainter.*;

@Component
public class RetryConsumer {

    private static final Logger log = LoggerFactory.getLogger(RetryConsumer.class);

    private final ConcurrentHashMap<String, AtomicInteger> attempts = new ConcurrentHashMap<>();

    @RabbitListener(
            queues = Phase08Config.MAIN_QUEUE,
            containerFactory = "retryListenerContainerFactory"
    )
    public void onMessage(@Payload Map<String, Object> payload,
                          @Header(AmqpHeaders.DELIVERY_TAG) long tag,
                          @Header(name = AmqpHeaders.REDELIVERED, required = false) Boolean redelivered) {
        String content = (String) payload.get("content");
        int failUntilAttempt = ((Number) payload.get("failUntilAttempt")).intValue();
        int attempt = attempts.computeIfAbsent(content, k -> new AtomicInteger()).incrementAndGet();

        if (attempt == 1) {
            log.info("{} {}  queue='{}'  deliveryTag={}  redelivered={}  (broker delivery — only one!)",
                    phase(8), deliver(), Phase08Config.MAIN_QUEUE, tag, redelivered);
        } else {
            log.info("{} {}  attempt {} starting (in-process retry, broker not involved)",
                    phase(8), retry(), attempt);
        }

        log.info("{} {}  content='{}' attempt={} failUntilAttempt={}",
                phase(8), handler(), content, attempt, failUntilAttempt);

        if (attempt <= failUntilAttempt) {
            log.warn("{} {}  attempt {} failing on purpose -> interceptor will sleep and retry",
                    phase(8), fail(), attempt);
            throw new IllegalStateException("Forced failure on attempt " + attempt);
        }
        log.info("{} {}  content='{}' succeeded on attempt {}",
                phase(8), done(), content, attempt);
    }
}
