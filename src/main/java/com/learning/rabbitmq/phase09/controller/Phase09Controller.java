package com.learning.rabbitmq.phase09.controller;

import com.learning.rabbitmq.common.ApiResponse;
import com.learning.rabbitmq.phase09.producer.PersistenceProducer;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

@RestController
@RequestMapping("/api/v1/phase9")
public class Phase09Controller {

    private final PersistenceProducer producer;

    public Phase09Controller(PersistenceProducer producer) {
        this.producer = producer;
    }

    /**
     * Intentionally NO consumer in this phase — we want messages to pile up
     * so you can stop the broker, restart it, and verify which queue/messages
     * survive.
     */
    @PostMapping("/persistent")
    public ApiResponse<Map<String, String>> persistent(@Valid @RequestBody Req req) {
        producer.sendPersistent(producer.durableQueueName(), req.content());
        return ApiResponse.ok("Sent to durable queue with PERSISTENT delivery mode",
                Map.of("queue", producer.durableQueueName()));
    }

    @PostMapping("/transient")
    public ApiResponse<Map<String, String>> transientMsg(@Valid @RequestBody Req req) {
        producer.sendTransient(producer.transientQueueName(), req.content());
        return ApiResponse.ok("Sent to non-durable queue with NON_PERSISTENT delivery mode",
                Map.of("queue", producer.transientQueueName()));
    }

    public record Req(@NotBlank String content) {}
}
