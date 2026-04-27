# RabbitMQ Mastery — Spring Boot

Beginner-to-advanced RabbitMQ learning project. Each phase lives in its own package (`phase01`, `phase02`, …) so concepts are isolated and independently runnable.

## Tech stack
- Java 17
- Spring Boot 3.3.x
- Spring AMQP
- RabbitMQ 3.13 (Docker)
- Maven

## Prerequisites
- JDK 17+
- Maven 3.9+
- Docker + Docker Compose

## Quick start

```bash
# Run the app (assumes RabbitMQ is already running on localhost:5672)
mvn spring-boot:run
```

Management UI: http://localhost:15672 (guest / guest)

### Don't have RabbitMQ locally?

If you already run RabbitMQ via Homebrew (`brew services start rabbitmq`), skip Docker entirely.

Otherwise, the included `docker-compose.yml` will start one for you:
```bash
docker compose up -d
```
Don't run both — they fight over ports 5672 / 15672.

## Phases

| # | Topic | Endpoint(s) | Key file(s) |
|---|---|---|---|
| 1 | Basic Queue (single producer → single consumer) | `POST /api/v1/phase1/publish` | `phase01/` |
| 2 | Multiple Consumers / round-robin | `POST /api/v1/phase2/publish?count=N` | `phase02/` |
| 3 | Work Queue + manual ack + retry-once | `POST /api/v1/phase3/submit` | `phase03/` |
| 4 | Fanout exchange (pub/sub: email/sms/push) | `POST /api/v1/phase4/notify` | `phase04/` |
| 5 | Direct exchange (info / warning / error) | `POST /api/v1/phase5/log` | `phase05/` |
| 6 | Topic exchange (`order.#`, `*.payment.*`, `#`) | `POST /api/v1/phase6/publish` | `phase06/` |
| 7 | Dead Letter Queue (DLX + DLQ) | `POST /api/v1/phase7/publish` | `phase07/` |
| 8 | Retry with exponential backoff + DLQ on exhaustion | `POST /api/v1/phase8/send` | `phase08/` |
| 9 | Persistence & durability (durable queue, persistent message) | `POST /api/v1/phase9/persistent`, `/transient` | `phase09/` |
| 10 | Mini system: Order → Payment → Notification | `POST /api/v1/orders` | `phase10/` |

Postman collection: [`postman/RabbitMQ-Mastery.postman_collection.json`](postman/RabbitMQ-Mastery.postman_collection.json)

## Architecture conventions

- `common/RabbitCommonConfig.java` declares the **shared** `RabbitTemplate` and `MessageConverter`. Phase configs only declare queues/exchanges/bindings — never these — to avoid duplicate-bean errors.
- `Jackson2JsonMessageConverter` is global. Payloads are JSON, viewable in the management UI.
- Manual-ack and retry behaviour are scoped via dedicated `*ListenerContainerFactory` beans. Phases that don't override get the auto-ack default from `application.yml`.
- Each phase has the same shape: `config/`, `producer/`, `consumer/`, `controller/`.

## Common interview questions

1. **Exchange types** — direct, fanout, topic, headers. When would you use each?
2. **Default exchange** — what is `""` and how does Spring's `convertAndSend(queueName, payload)` use it? *(Default exchange routes to queue whose name == routing key.)*
3. **Durability vs persistence** — which flag does what? (Queue durable = definition survives restart. Message persistent = body written to disk. Both needed for at-rest durability.)
4. **Ack modes** — `auto`, `manual`, `none`. Why is manual ack important for work queues?
5. **Prefetch (QoS)** — what does `prefetch=1` do, and why does it matter for fairness?
6. **Dead Letter Queue** — what are the three triggers? *(Reject with requeue=false, TTL expiry, max-length.)*
7. **Stateful vs stateless retry** in Spring AMQP — what's the difference? *(Stateless holds the message in memory and re-invokes the listener. Stateful uses a message header to track attempts so the broker sees redeliveries — useful when retry intervals exceed broker timeouts.)*
8. **Publisher confirms vs publisher returns** — confirms tell you the broker accepted the message; returns tell you the message was unroutable (no matching binding).
9. **Idempotency** — message redelivery is "at-least-once". How do you make consumers idempotent? *(Dedup key in DB, idempotency-key headers, conditional updates.)*
10. **Push vs pull** — RabbitMQ pushes; Kafka pulls. Implication for back-pressure?
11. **Routing-key wildcards in topic exchange** — `*` = exactly one word, `#` = zero or more words.
12. **Queue mirroring / quorum queues** — what's the modern HA pattern? *(Quorum queues replace classic mirrored queues since RabbitMQ 3.8.)*

## Common mistakes (and how to avoid them)

- **Auto-acking long tasks.** With `auto` ack, Spring acks before the task completes. If the worker crashes, the message is gone. → Use **manual ack** for long-running work (Phase 3 pattern).
- **Forgetting `prefetch=1` on slow workers.** A worker with prefetch 50 will hog 50 messages even if it processes them slowly, starving other workers. → Set `prefetch=1` for fairness on heavy tasks.
- **Throwing a generic `RuntimeException` and expecting DLQ.** Default behaviour requeues forever (poison-message loop). → Throw `AmqpRejectAndDontRequeueException` for a one-shot reject, **or** wire a retry interceptor with a `RepublishMessageRecoverer` (Phase 7 / 8).
- **Declaring durable queue but sending non-persistent messages.** Queue survives restart but messages don't. → Use both (Phase 9).
- **Mismatched queue arguments.** If a queue already exists with different `x-dead-letter-exchange`, the redeclaration **fails** and the channel closes. → Delete the old queue from the management UI when you change DLX wiring.
- **Topic-exchange wildcard confusion.** `*` matches *exactly one* segment, `#` matches *zero or more*. `*.payment.*` does NOT match `payment.success` (only two segments).
- **Logging payloads with PII.** Convenient during learning, dangerous in prod. Strip or mask before logging in real systems.
- **Publishing on the listener thread without idempotency.** If your consumer publishes downstream and crashes after publish but before ack, the message will be reprocessed *and* the downstream message will be sent again. Either use the **transactional outbox** pattern, or make downstream consumers idempotent.
- **Overusing fanout for everything.** Fanout couples producer to "everyone listens" — adding a new consumer is fine, but filtering requires consumer-side logic. Use **topic** when you want consumers to opt in by pattern (Phase 6).
- **No DLQ.** "Just retry forever" looks fine until poison messages fill the queue and block real work. Always have a terminal sink (Phase 7 + 8).
