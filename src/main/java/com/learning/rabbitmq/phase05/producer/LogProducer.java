package com.learning.rabbitmq.phase05.producer;

import com.learning.rabbitmq.phase05.config.Phase05Config;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.stereotype.Component;

import java.util.Map;

import com.learning.rabbitmq.common.LogPainter;
import static com.learning.rabbitmq.common.LogPainter.phase;
import static com.learning.rabbitmq.common.LogPainter.producer;
import static com.learning.rabbitmq.common.LogPainter.done;

@Component
public class LogProducer {

    private static final Logger log = LoggerFactory.getLogger(LogProducer.class);

    private final RabbitTemplate rabbitTemplate;

    public LogProducer(RabbitTemplate rabbitTemplate) {
        this.rabbitTemplate = rabbitTemplate;
    }

    public void publish(String level, String message) {
        Map<String, Object> payload = Map.of("level", level, "message", message);
        log.info("{} {}  invoked  level='{}' message='{}'", phase(5), producer(), level, message);
        log.info("{} {}  exchange='{}'  type=direct  routingKey='{}'  (exact-match dispatch)",
                phase(5), LogPainter.publish(), Phase05Config.DIRECT_EXCHANGE, level);

        rabbitTemplate.convertAndSend(Phase05Config.DIRECT_EXCHANGE, level, payload);

        log.info("{} {}  basic.publish sent  -> broker delivers to queue bound with key='{}'",
                phase(5), done(), level);
    }
}
