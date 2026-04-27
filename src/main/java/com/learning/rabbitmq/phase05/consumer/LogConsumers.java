package com.learning.rabbitmq.phase05.consumer;

import com.learning.rabbitmq.phase05.config.Phase05Config;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.amqp.support.AmqpHeaders;
import org.springframework.messaging.handler.annotation.Header;
import org.springframework.messaging.handler.annotation.Payload;
import org.springframework.stereotype.Component;

import java.util.Map;

import static com.learning.rabbitmq.common.LogPainter.*;

@Component
public class LogConsumers {

    private static final Logger log = LoggerFactory.getLogger(LogConsumers.class);

    @RabbitListener(queues = Phase05Config.INFO_QUEUE)
    public void onInfo(@Payload Map<String, Object> p,
                       @Header(AmqpHeaders.RECEIVED_ROUTING_KEY) String key) {
        log.info("{} {}  {}  queue='{}'  routingKey='{}'",
                phase(5), deliver(), c(BOLD + GREEN, "INFO  <-"), Phase05Config.INFO_QUEUE, key);
        log.info("{} {}  message='{}'", phase(5), process(), p.get("message"));
    }

    @RabbitListener(queues = Phase05Config.WARN_QUEUE)
    public void onWarn(@Payload Map<String, Object> p,
                       @Header(AmqpHeaders.RECEIVED_ROUTING_KEY) String key) {
        log.warn("{} {}  {}  queue='{}'  routingKey='{}'",
                phase(5), deliver(), c(BOLD + YELLOW, "WARN  <-"), Phase05Config.WARN_QUEUE, key);
        log.warn("{} {}  message='{}'", phase(5), process(), p.get("message"));
    }

    @RabbitListener(queues = Phase05Config.ERROR_QUEUE)
    public void onError(@Payload Map<String, Object> p,
                        @Header(AmqpHeaders.RECEIVED_ROUTING_KEY) String key) {
        log.error("{} {}  {}  queue='{}'  routingKey='{}'",
                phase(5), deliver(), c(BOLD + RED, "ERROR <-"), Phase05Config.ERROR_QUEUE, key);
        log.error("{} {}  message='{}'", phase(5), process(), p.get("message"));
    }
}
