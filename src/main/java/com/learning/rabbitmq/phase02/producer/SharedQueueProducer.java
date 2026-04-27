package com.learning.rabbitmq.phase02.producer;

import com.learning.rabbitmq.phase02.config.Phase02Config;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.stereotype.Component;

import java.util.Map;

import static com.learning.rabbitmq.common.LogPainter.*;

@Component
public class SharedQueueProducer {

    private static final Logger log = LoggerFactory.getLogger(SharedQueueProducer.class);

    private final RabbitTemplate rabbitTemplate;

    public SharedQueueProducer(RabbitTemplate rabbitTemplate) {
        this.rabbitTemplate = rabbitTemplate;
    }

    public void sendBatch(int count) {
        log.info("{} {}  invoked  count={}", phase(2), producer(), count);
        if (count <= 0) {
            log.info("{} {}  count<=0 -> nothing to publish", phase(2), warn());
            return;
        }
        long t0 = System.currentTimeMillis();
        for (int i = 1; i <= count; i++) {
            Map<String, Object> payload = Map.of("seq", i, "content", "task-" + i);
            rabbitTemplate.convertAndSend(Phase02Config.SHARED_QUEUE, payload);
            log.info("{} {}  -> seq={}  routingKey='{}'", phase(2), publish(), i, Phase02Config.SHARED_QUEUE);
        }
        log.info("{} {}  batch published  count={}  ({} ms)",
                phase(2), done(), count, System.currentTimeMillis() - t0);
    }
}
