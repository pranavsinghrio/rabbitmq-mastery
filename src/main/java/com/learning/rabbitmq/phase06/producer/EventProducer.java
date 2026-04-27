package com.learning.rabbitmq.phase06.producer;

import com.learning.rabbitmq.phase06.config.Phase06Config;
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
public class EventProducer {

    private static final Logger log = LoggerFactory.getLogger(EventProducer.class);

    private final RabbitTemplate rabbitTemplate;

    public EventProducer(RabbitTemplate rabbitTemplate) {
        this.rabbitTemplate = rabbitTemplate;
    }

    public void publish(String topic, Map<String, Object> payload) {
        log.info("{} {}  invoked  topic='{}'", phase(6), producer(), topic);
        log.info("{} {}  payload {}", phase(6), build(), payload);
        log.info("{} {}  exchange='{}'  type=topic  routingKey='{}'  (wildcard match: order.# / *.payment.* / #)",
                phase(6), LogPainter.publish(), Phase06Config.TOPIC_EXCHANGE, topic);

        rabbitTemplate.convertAndSend(Phase06Config.TOPIC_EXCHANGE, topic, payload);

        log.info("{} {}  basic.publish sent  -> broker matches against 3 binding patterns",
                phase(6), done());
    }
}
