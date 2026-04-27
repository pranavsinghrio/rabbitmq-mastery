package com.learning.rabbitmq.phase08.controller;

import com.learning.rabbitmq.common.ApiResponse;
import com.learning.rabbitmq.phase08.producer.RetryDemoProducer;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/phase8")
public class Phase08Controller {

    private final RetryDemoProducer producer;

    public Phase08Controller(RetryDemoProducer producer) {
        this.producer = producer;
    }

    @PostMapping("/send")
    public ApiResponse<Void> send(@Valid @RequestBody RetryRequest req) {
        producer.send(req.content(), req.failUntilAttempt());
        return ApiResponse.ok("Submitted; retry interceptor will handle failures");
    }

    public record RetryRequest(@NotBlank String content, int failUntilAttempt) {}
}
