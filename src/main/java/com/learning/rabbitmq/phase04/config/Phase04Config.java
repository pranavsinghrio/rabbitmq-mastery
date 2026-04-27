package com.learning.rabbitmq.phase04.config;

import org.springframework.amqp.core.Binding;
import org.springframework.amqp.core.BindingBuilder;
import org.springframework.amqp.core.FanoutExchange;
import org.springframework.amqp.core.Queue;
import org.springframework.amqp.core.QueueBuilder;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class Phase04Config {

    public static final String FANOUT_EXCHANGE = "notifications.fanout";

    public static final String EMAIL_QUEUE = "phase4.email.queue";
    public static final String SMS_QUEUE   = "phase4.sms.queue";
    public static final String PUSH_QUEUE  = "phase4.push.queue";

    @Bean
    public FanoutExchange notificationsFanoutExchange() {
        return new FanoutExchange(FANOUT_EXCHANGE, true, false);
    }

    @Bean public Queue emailQueue() { return QueueBuilder.durable(EMAIL_QUEUE).build(); }
    @Bean public Queue smsQueue()   { return QueueBuilder.durable(SMS_QUEUE).build(); }
    @Bean public Queue pushQueue()  { return QueueBuilder.durable(PUSH_QUEUE).build(); }

    @Bean public Binding emailBinding(FanoutExchange ex) { return BindingBuilder.bind(emailQueue()).to(ex); }
    @Bean public Binding smsBinding(FanoutExchange ex)   { return BindingBuilder.bind(smsQueue()).to(ex); }
    @Bean public Binding pushBinding(FanoutExchange ex)  { return BindingBuilder.bind(pushQueue()).to(ex); }
}
