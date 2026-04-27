package com.learning.rabbitmq.phase05.controller;

import com.learning.rabbitmq.common.ApiResponse;
import com.learning.rabbitmq.phase05.producer.LogProducer;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/phase5")
public class Phase05Controller {

    private final LogProducer producer;

    public Phase05Controller(LogProducer producer) {
        this.producer = producer;
    }

    @PostMapping("/log")
    public ApiResponse<Void> publish(@Valid @RequestBody LogRequest req) {
        producer.publish(req.level(), req.message());
        return ApiResponse.ok("Routed by direct exchange with key='" + req.level() + "'");
    }

    public record LogRequest(
            @NotBlank @Pattern(regexp = "info|warning|error") String level,
            @NotBlank String message
    ) {}
}
