package com.learning.rabbitmq.phase09.producer;

import com.learning.rabbitmq.phase09.config.Phase09Config;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.amqp.core.MessageDeliveryMode;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.stereotype.Component;

import java.util.Map;

import static com.learning.rabbitmq.common.LogPainter.*;

@Component
public class PersistenceProducer {

    private static final Logger log = LoggerFactory.getLogger(PersistenceProducer.class);

    private final RabbitTemplate rabbitTemplate;

    public PersistenceProducer(RabbitTemplate rabbitTemplate) {
        this.rabbitTemplate = rabbitTemplate;
    }

    public void sendPersistent(String queueName, String content) {
        log.info("{} {}  invoked  queue='{}' content='{}'", phase(9), producer(), queueName, content);
        log.info("{} {}  setting delivery_mode = 2 (PERSISTENT — body fsynced to disk)",
                phase(9), build());

        rabbitTemplate.convertAndSend(queueName, Map.of("content", content), m -> {
            m.getMessageProperties().setDeliveryMode(MessageDeliveryMode.PERSISTENT);
            return m;
        });

        log.info("{} {}  basic.publish sent  durable_queue + persistent_message = survives broker restart",
                phase(9), done());
    }

    public void sendTransient(String queueName, String content) {
        log.info("{} {}  invoked  queue='{}' content='{}'", phase(9), producer(), queueName, content);
        log.info("{} {}  setting delivery_mode = 1 (NON_PERSISTENT — RAM only)",
                phase(9), build());

        rabbitTemplate.convertAndSend(queueName, Map.of("content", content), m -> {
            m.getMessageProperties().setDeliveryMode(MessageDeliveryMode.NON_PERSISTENT);
            return m;
        });

        log.info("{} {}  basic.publish sent  non-durable queue + non-persistent message = lost on restart",
                phase(9), done());
    }

    public String durableQueueName()   { return Phase09Config.DURABLE_QUEUE; }
    public String transientQueueName() { return Phase09Config.TRANSIENT_QUEUE; }
}
