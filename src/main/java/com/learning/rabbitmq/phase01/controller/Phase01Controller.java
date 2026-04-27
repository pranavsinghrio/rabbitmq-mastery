package com.learning.rabbitmq.phase01.controller;

import com.learning.rabbitmq.common.ApiResponse;
import com.learning.rabbitmq.phase01.producer.BasicProducer;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

@RestController
@RequestMapping("/api/v1/phase1")
public class Phase01Controller {

    private final BasicProducer producer;

    public Phase01Controller(BasicProducer producer) {
        this.producer = producer;
    }

    @PostMapping("/publish")
    public ApiResponse<Map<String, String>> publish(@Valid @RequestBody PublishRequest request) {
        String messageId = producer.send(request.content());
        return ApiResponse.ok(
                "Message published to phase1.basic.queue",
                Map.of("messageId", messageId)
        );
    }

    /** Request DTO — record keeps it terse and immutable. */
    public record PublishRequest(@NotBlank String content) {}
}
