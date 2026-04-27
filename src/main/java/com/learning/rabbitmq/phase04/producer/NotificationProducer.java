package com.learning.rabbitmq.phase04.producer;

import com.learning.rabbitmq.phase04.config.Phase04Config;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.stereotype.Component;

import java.util.Map;

import com.learning.rabbitmq.common.LogPainter;
import static com.learning.rabbitmq.common.LogPainter.phase;
import static com.learning.rabbitmq.common.LogPainter.producer;
import static com.learning.rabbitmq.common.LogPainter.build;
import static com.learning.rabbitmq.common.LogPainter.done;

@Component
public class NotificationProducer {

    private static final Logger log = LoggerFactory.getLogger(NotificationProducer.class);

    private final RabbitTemplate rabbitTemplate;

    public NotificationProducer(RabbitTemplate rabbitTemplate) {
        this.rabbitTemplate = rabbitTemplate;
    }

    public void publish(String userId, String message) {
        Map<String, Object> payload = Map.of("userId", userId, "message", message);

        log.info("{} {}  invoked  userId='{}' message='{}'", phase(4), producer(), userId, message);
        log.info("{} {}  payload {}", phase(4), build(), payload);
        log.info("{} {}  exchange='{}'  type=fanout  routingKey='' (ignored)  -> 3 deliveries",
                phase(4), LogPainter.publish(), Phase04Config.FANOUT_EXCHANGE);

        rabbitTemplate.convertAndSend(Phase04Config.FANOUT_EXCHANGE, "", payload);

        log.info("{} {}  basic.publish sent  -> broker copies to email/sms/push queues",
                phase(4), done());
    }
}
