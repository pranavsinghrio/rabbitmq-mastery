package com.learning.rabbitmq.phase01.producer;

import com.learning.rabbitmq.phase01.config.Phase01Config;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.stereotype.Component;

import java.util.Map;
import java.util.UUID;

import static com.learning.rabbitmq.common.LogPainter.*;

@Component
public class BasicProducer {

    private static final Logger log = LoggerFactory.getLogger(BasicProducer.class);

    private final RabbitTemplate rabbitTemplate;

    public BasicProducer(RabbitTemplate rabbitTemplate) {
        this.rabbitTemplate = rabbitTemplate;
    }

    public String send(String content) {
        long t0 = System.currentTimeMillis();
        String messageId = UUID.randomUUID().toString();
        Map<String, Object> payload = Map.of("messageId", messageId, "content", content);

        log.info("{} {}  invoked  content='{}'",                phase(1), producer(), content);
        log.info("{} {}  payload  {}",                          phase(1), build(),    payload);
        log.info("{} {}  exchange='' (default)  routingKey='{}' messageId={}",
                phase(1), publish(), Phase01Config.BASIC_QUEUE, messageId);

        // Default exchange ("") + routing key == queue name -> AMQP basic.publish
        rabbitTemplate.convertAndSend(Phase01Config.BASIC_QUEUE, payload);

        log.info("{} {}  basic.publish frame sent  ({} ms)",    phase(1), done(),
                System.currentTimeMillis() - t0);
        return messageId;
    }
}
