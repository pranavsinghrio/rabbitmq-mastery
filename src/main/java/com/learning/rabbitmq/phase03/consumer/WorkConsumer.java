package com.learning.rabbitmq.phase03.consumer;

import com.learning.rabbitmq.phase03.config.Phase03Config;
import com.rabbitmq.client.Channel;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.amqp.support.AmqpHeaders;
import org.springframework.messaging.handler.annotation.Header;
import org.springframework.messaging.handler.annotation.Payload;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.util.Map;

import static com.learning.rabbitmq.common.LogPainter.*;

@Component
public class WorkConsumer {

    private static final Logger log = LoggerFactory.getLogger(WorkConsumer.class);

    @RabbitListener(
            queues = Phase03Config.WORK_QUEUE,
            containerFactory = "manualAckListenerContainerFactory"
    )
    public void onMessage(@Payload Map<String, Object> payload,
                          Channel channel,
                          @Header(AmqpHeaders.DELIVERY_TAG) long deliveryTag,
                          @Header(name = AmqpHeaders.REDELIVERED, required = false) Boolean redelivered) throws IOException {

        long t0 = System.currentTimeMillis();
        String task = (String) payload.get("task");
        int costMillis = ((Number) payload.get("costMillis")).intValue();
        boolean shouldFail = Boolean.TRUE.equals(payload.get("shouldFail"));

        log.info("{} {}  queue='{}'  deliveryTag={}  redelivered={}",
                phase(3), deliver(), Phase03Config.WORK_QUEUE, deliveryTag, redelivered);
        log.info("{} {}  task='{}'  costMillis={}  shouldFail={}",
                phase(3), handler(), task, costMillis, shouldFail);

        try {
            log.info("{} {}  simulating heavy work for {} ms ...", phase(3), process(), costMillis);
            Thread.sleep(costMillis);

            if (shouldFail) {
                throw new IllegalStateException("Simulated processing failure");
            }
            channel.basicAck(deliveryTag, false);
            log.info("{} {}  basicAck(deliveryTag={})  task='{}'  ({} ms)",
                    phase(3), ack(), deliveryTag, task, System.currentTimeMillis() - t0);

        } catch (InterruptedException ie) {
            Thread.currentThread().interrupt();
            channel.basicNack(deliveryTag, false, true);
            log.warn("{} {}  interrupted -> basicNack(requeue=true)", phase(3), nack());
        } catch (Exception ex) {
            boolean requeue = !Boolean.TRUE.equals(redelivered);
            log.warn("{} {}  task='{}' cause='{}'  -> basicNack(requeue={})",
                    phase(3), fail(), task, ex.getMessage(), requeue);
            channel.basicNack(deliveryTag, false, requeue);
            log.info("{} {}  basicNack sent  requeue={}  {} ",
                    phase(3), nack(), requeue,
                    requeue ? "(broker will redeliver)" : "(message dropped — would land in DLQ if wired)");
        }
    }
}
