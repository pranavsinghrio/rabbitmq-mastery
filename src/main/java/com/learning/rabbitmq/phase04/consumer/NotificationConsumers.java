package com.learning.rabbitmq.phase04.consumer;

import com.learning.rabbitmq.phase04.config.Phase04Config;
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
public class NotificationConsumers {

    private static final Logger log = LoggerFactory.getLogger(NotificationConsumers.class);

    @RabbitListener(queues = Phase04Config.EMAIL_QUEUE)
    public void onEmail(@Payload Map<String, Object> p,
                        @Header(AmqpHeaders.DELIVERY_TAG) long tag) {
        log.info("{} {}  {}  queue='{}'  deliveryTag={}",
                phase(4), deliver(), c(BOLD + GREEN, "EMAIL <-"), Phase04Config.EMAIL_QUEUE, tag);
        log.info("{} {}  sending EMAIL to userId={} body='{}'",
                phase(4), process(), p.get("userId"), p.get("message"));
        log.info("{} {}  EMAIL sent", phase(4), ack());
    }

    @RabbitListener(queues = Phase04Config.SMS_QUEUE)
    public void onSms(@Payload Map<String, Object> p,
                      @Header(AmqpHeaders.DELIVERY_TAG) long tag) {
        log.info("{} {}  {}  queue='{}'  deliveryTag={}",
                phase(4), deliver(), c(BOLD + YELLOW, "SMS   <-"), Phase04Config.SMS_QUEUE, tag);
        log.info("{} {}  sending SMS to userId={} body='{}'",
                phase(4), process(), p.get("userId"), p.get("message"));
        log.info("{} {}  SMS sent", phase(4), ack());
    }

    @RabbitListener(queues = Phase04Config.PUSH_QUEUE)
    public void onPush(@Payload Map<String, Object> p,
                       @Header(AmqpHeaders.DELIVERY_TAG) long tag) {
        log.info("{} {}  {}  queue='{}'  deliveryTag={}",
                phase(4), deliver(), c(BOLD + MAGENTA, "PUSH  <-"), Phase04Config.PUSH_QUEUE, tag);
        log.info("{} {}  sending PUSH to userId={} body='{}'",
                phase(4), process(), p.get("userId"), p.get("message"));
        log.info("{} {}  PUSH sent", phase(4), ack());
    }
}
