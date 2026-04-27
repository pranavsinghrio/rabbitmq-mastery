package com.learning.rabbitmq.phase07.controller;

import com.learning.rabbitmq.common.ApiResponse;
import com.learning.rabbitmq.phase07.producer.DlqDemoProducer;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/phase7")
public class Phase07Controller {

    private final DlqDemoProducer producer;

    public Phase07Controller(DlqDemoProducer producer) {
        this.producer = producer;
    }

    @PostMapping("/publish")
    public ApiResponse<Void> publish(@Valid @RequestBody DlqRequest req) {
        producer.send(req.content(), req.poison());
        return ApiResponse.ok(req.poison()
                ? "Sent poison message — expect it in phase7.dlq"
                : "Sent normal message");
    }

    public record DlqRequest(@NotBlank String content, boolean poison) {}
}
