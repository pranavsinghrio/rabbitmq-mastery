package com.learning.rabbitmq.phase10.event;

import java.math.BigDecimal;
import java.time.Instant;

/**
 * All events for the mini Order/Payment/Notification system.
 * Records are immutable, JSON-friendly, and read like a contract.
 */
public final class OrderEvents {

    public record OrderCreated(
            String orderId,
            String customerEmail,
            BigDecimal amount,
            Instant createdAt
    ) {}

    public record OrderPaid(
            String orderId,
            String paymentRef,
            Instant paidAt
    ) {}

    public record OrderPaymentFailed(
            String orderId,
            String reason,
            Instant failedAt
    ) {}

    private OrderEvents() {}
}
