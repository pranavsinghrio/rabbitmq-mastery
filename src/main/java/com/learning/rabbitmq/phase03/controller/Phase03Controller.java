package com.learning.rabbitmq.phase03.controller;

import com.learning.rabbitmq.common.ApiResponse;
import com.learning.rabbitmq.phase03.producer.WorkProducer;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/phase3")
public class Phase03Controller {

    private final WorkProducer producer;

    public Phase03Controller(WorkProducer producer) {
        this.producer = producer;
    }

    @PostMapping("/submit")
    public ApiResponse<Void> submit(@Valid @RequestBody WorkRequest req) {
        producer.submit(req.task(), req.costMillis(), req.shouldFail());
        return ApiResponse.ok("Task submitted to phase3.work.queue");
    }

    public record WorkRequest(@NotBlank String task, int costMillis, boolean shouldFail) {}
}
