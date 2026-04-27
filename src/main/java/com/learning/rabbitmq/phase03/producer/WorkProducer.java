package com.learning.rabbitmq.phase03.producer;

import com.learning.rabbitmq.phase03.config.Phase03Config;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.stereotype.Component;

import java.util.Map;

import static com.learning.rabbitmq.common.LogPainter.*;

@Component
public class WorkProducer {

    private static final Logger log = LoggerFactory.getLogger(WorkProducer.class);

    private final RabbitTemplate rabbitTemplate;

    public WorkProducer(RabbitTemplate rabbitTemplate) {
        this.rabbitTemplate = rabbitTemplate;
    }

    public void submit(String task, int costMillis, boolean shouldFail) {
        Map<String, Object> payload = Map.of("task", task, "costMillis", costMillis, "shouldFail", shouldFail);
        log.info("{} {}  invoked  task='{}' costMillis={} shouldFail={}",
                phase(3), producer(), task, costMillis, shouldFail);
        log.info("{} {}  payload {}", phase(3), build(), payload);
        log.info("{} {}  exchange='' (default)  routingKey='{}'  (manual-ack consumer + prefetch=1)",
                phase(3), publish(), Phase03Config.WORK_QUEUE);

        rabbitTemplate.convertAndSend(Phase03Config.WORK_QUEUE, payload);

        log.info("{} {}  submitted to work queue", phase(3), done());
    }
}
