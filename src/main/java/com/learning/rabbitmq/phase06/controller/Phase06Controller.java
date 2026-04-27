package com.learning.rabbitmq.phase06.controller;

import com.learning.rabbitmq.common.ApiResponse;
import com.learning.rabbitmq.phase06.producer.EventProducer;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

@RestController
@RequestMapping("/api/v1/phase6")
public class Phase06Controller {

    private final EventProducer producer;

    public Phase06Controller(EventProducer producer) {
        this.producer = producer;
    }

    @PostMapping("/publish")
    public ApiResponse<Void> publish(@Valid @RequestBody EventRequest req) {
        producer.publish(req.topic(), Map.of("event", req.event()));
        return ApiResponse.ok("Published with topic='" + req.topic() + "'");
    }

    public record EventRequest(@NotBlank String topic, @NotBlank String event) {}
}
