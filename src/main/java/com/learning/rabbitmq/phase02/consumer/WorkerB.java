package com.learning.rabbitmq.phase02.consumer;

import com.learning.rabbitmq.phase02.config.Phase02Config;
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
public class WorkerB {

    private static final Logger log = LoggerFactory.getLogger(WorkerB.class);

    @RabbitListener(queues = Phase02Config.SHARED_QUEUE)
    public void onMessage(@Payload Map<String, Object> payload,
                          @Header(AmqpHeaders.DELIVERY_TAG) long deliveryTag) {
        log.info("{} {}  {}  seq={}  deliveryTag={}",
                phase(2), deliver(), c(BOLD + MAGENTA, "WorkerB <-"),
                payload.get("seq"), deliveryTag);
        log.info("{} {}  WorkerB done  seq={}",
                phase(2), ack(), payload.get("seq"));
    }
}
