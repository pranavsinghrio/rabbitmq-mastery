package com.learning.rabbitmq.phase04.controller;

import com.learning.rabbitmq.common.ApiResponse;
import com.learning.rabbitmq.phase04.producer.NotificationProducer;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/phase4")
public class Phase04Controller {

    private final NotificationProducer producer;

    public Phase04Controller(NotificationProducer producer) {
        this.producer = producer;
    }

    @PostMapping("/notify")
    public ApiResponse<Void> notifyAll(@Valid @RequestBody NotifyRequest req) {
        producer.publish(req.userId(), req.message());
        return ApiResponse.ok("Fanout published — email/sms/push consumers will receive it");
    }

    public record NotifyRequest(@NotBlank String userId, @NotBlank String message) {}
}
