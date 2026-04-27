package com.learning.rabbitmq.phase08.producer;

import com.learning.rabbitmq.phase08.config.Phase08Config;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.stereotype.Component;

import java.util.Map;

import static com.learning.rabbitmq.common.LogPainter.*;

@Component
public class RetryDemoProducer {

    private static final Logger log = LoggerFactory.getLogger(RetryDemoProducer.class);

    private final RabbitTemplate rabbitTemplate;

    public RetryDemoProducer(RabbitTemplate rabbitTemplate) {
        this.rabbitTemplate = rabbitTemplate;
    }

    public void send(String content, int failUntilAttempt) {
        Map<String, Object> payload = Map.of("content", content, "failUntilAttempt", failUntilAttempt);
        log.info("{} {}  invoked  content='{}' failUntilAttempt={}",
                phase(8), producer(), content, failUntilAttempt);
        log.info("{} {}  payload {}", phase(8), build(), payload);
        log.info("{} {}  routingKey='{}'  (consumer uses retry interceptor: 3 attempts, 500/1000/2000 ms backoff)",
                phase(8), publish(), Phase08Config.MAIN_QUEUE);

        rabbitTemplate.convertAndSend(Phase08Config.MAIN_QUEUE, payload);

        log.info("{} {}  submitted", phase(8), done());
    }
}
