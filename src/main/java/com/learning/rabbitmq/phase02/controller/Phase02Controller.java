package com.learning.rabbitmq.phase02.controller;

import com.learning.rabbitmq.common.ApiResponse;
import com.learning.rabbitmq.phase02.producer.SharedQueueProducer;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

@RestController
@RequestMapping("/api/v1/phase2")
public class Phase02Controller {

    private final SharedQueueProducer producer;

    public Phase02Controller(SharedQueueProducer producer) {
        this.producer = producer;
    }

    @PostMapping("/publish")
    public ApiResponse<Map<String, Integer>> publishBatch(@RequestParam(defaultValue = "6") int count) {
        producer.sendBatch(count);
        return ApiResponse.ok("Published batch", Map.of("count", count));
    }
}
