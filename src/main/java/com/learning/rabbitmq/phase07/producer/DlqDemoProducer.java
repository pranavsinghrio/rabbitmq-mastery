package com.learning.rabbitmq.phase07.producer;

import com.learning.rabbitmq.phase07.config.Phase07Config;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.stereotype.Component;

import java.util.Map;

import static com.learning.rabbitmq.common.LogPainter.*;

@Component
public class DlqDemoProducer {

    private static final Logger log = LoggerFactory.getLogger(DlqDemoProducer.class);

    private final RabbitTemplate rabbitTemplate;

    public DlqDemoProducer(RabbitTemplate rabbitTemplate) {
        this.rabbitTemplate = rabbitTemplate;
    }

    public void send(String content, boolean poison) {
        Map<String, Object> payload = Map.of("content", content, "poison", poison);

        log.info("{} {}  invoked  content='{}' poison={}", phase(7), producer(), content, poison);
        log.info("{} {}  payload {}", phase(7), build(), payload);
        log.info("{} {}  exchange=''  routingKey='{}'  (queue has DLX={} routingKey={})",
                phase(7), publish(),
                Phase07Config.MAIN_QUEUE, Phase07Config.DLX, Phase07Config.DLQ_KEY);

        rabbitTemplate.convertAndSend(Phase07Config.MAIN_QUEUE, payload);

        log.info("{} {}  message sent  {}", phase(7), done(),
                poison ? "(consumer will throw → broker dead-letters to DLX → DLQ)" : "");
    }
}
