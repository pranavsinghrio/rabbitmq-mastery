package com.learning.rabbitmq.phase10.controller;

import com.learning.rabbitmq.common.ApiResponse;
import com.learning.rabbitmq.phase10.event.OrderEvents.OrderCreated;
import com.learning.rabbitmq.phase10.service.OrderService;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.math.BigDecimal;

@RestController
@RequestMapping("/api/v1/orders")
public class Phase10Controller {

    private final OrderService orderService;

    public Phase10Controller(OrderService orderService) {
        this.orderService = orderService;
    }

    @PostMapping
    public ApiResponse<OrderCreated> placeOrder(@Valid @RequestBody PlaceOrderRequest req) {
        OrderCreated event = orderService.placeOrder(req.customerEmail(), req.amount());
        return ApiResponse.ok("Order placed; payment + notification will follow asynchronously", event);
    }

    public record PlaceOrderRequest(
            @NotNull @Email String customerEmail,
            @NotNull @Positive BigDecimal amount
    ) {}
}
