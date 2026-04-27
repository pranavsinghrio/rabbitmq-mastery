package com.learning.rabbitmq.common;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.amqp.core.Binding;
import org.springframework.amqp.core.Exchange;
import org.springframework.amqp.core.Queue;
import org.springframework.boot.context.event.ApplicationReadyEvent;
import org.springframework.context.ApplicationContext;
import org.springframework.context.ApplicationListener;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Map;
import java.util.TreeMap;

import static com.learning.rabbitmq.common.LogPainter.*;

/**
 * Prints a coloured topology summary the moment Spring Boot finishes booting.
 * Reads every Queue / Exchange / Binding bean and lists them grouped — so when
 * you start the app you immediately see WHAT was declared on the broker.
 */
@Component
public class StartupBanner implements ApplicationListener<ApplicationReadyEvent> {

    private static final Logger log = LoggerFactory.getLogger(StartupBanner.class);

    @Override
    public void onApplicationEvent(ApplicationReadyEvent event) {
        ApplicationContext ctx = event.getApplicationContext();

        Map<String, Queue>    queues    = new TreeMap<>(ctx.getBeansOfType(Queue.class));
        Map<String, Exchange> exchanges = new TreeMap<>(ctx.getBeansOfType(Exchange.class));
        Map<String, Binding>  bindings  = new TreeMap<>(ctx.getBeansOfType(Binding.class));

        StringBuilder b = new StringBuilder("\n");
        String hr = c(BOLD + CYAN,
                "===============================================================");

        b.append(hr).append('\n')
         .append(c(BOLD + CYAN, "RabbitMQ Mastery — Startup Topology")).append('\n')
         .append(hr).append('\n');

        b.append(c(BOLD + BLUE, "QUEUES (" + queues.size() + ")\n"));
        for (Queue q : queues.values()) {
            String name = String.format("%-32s", q.getName());
            String dur  = q.isDurable() ? c(GREEN, "durable=true ") : c(YELLOW, "durable=false");
            String args = q.getArguments().isEmpty() ? "" : c(DIM, "  args=" + q.getArguments());
            b.append("  • ").append(c(WHITE, name)).append(" ").append(dur).append(args).append('\n');
        }

        b.append('\n').append(c(BOLD + BLUE, "EXCHANGES (" + exchanges.size() + ")\n"));
        for (Exchange ex : exchanges.values()) {
            String name = String.format("%-32s", ex.getName());
            String type = String.format("%-7s", ex.getType());
            String dur  = ex.isDurable() ? c(GREEN, "durable=true") : c(YELLOW, "durable=false");
            b.append("  • ").append(c(WHITE, name))
             .append(" type=").append(c(MAGENTA, type))
             .append(" ").append(dur).append('\n');
        }

        b.append('\n').append(c(BOLD + BLUE, "BINDINGS (" + bindings.size() + ")\n"));
        for (Binding bd : bindings.values()) {
            String key = bd.getRoutingKey().isEmpty() ? "(none)" : bd.getRoutingKey();
            b.append("  • ")
             .append(c(WHITE, String.format("%-26s", bd.getExchange())))
             .append(c(YELLOW, "  --[" + key + "]-->  "))
             .append(c(WHITE, bd.getDestination()))
             .append('\n');
        }

        b.append('\n')
         .append(startup())
         .append(c(GREEN, " Application ready: "))
         .append(c(BOLD + CYAN, "http://localhost:8080"))
         .append('\n')
         .append(startup())
         .append(c(GREEN, " RabbitMQ mgmt UI:  "))
         .append(c(BOLD + CYAN, "http://localhost:15672  (guest / guest)"))
         .append('\n')
         .append(hr);

        log.info(b.toString());

        // Phase summary table — single-line legend per phase
        log.info("");
        log.info(c(BOLD + WHITE, "Phases:"));
        for (PhaseInfo p : phaseSummary()) {
            log.info("  {}  POST {}  {} ",
                    phase(p.n()),
                    c(CYAN, p.endpoint()),
                    c(DIM, "— " + p.summary()));
        }
        log.info("");
    }

    private List<PhaseInfo> phaseSummary() {
        return List.of(
            new PhaseInfo(1,  "/api/v1/phase1/publish",        "Basic queue (default exchange + implicit binding)"),
            new PhaseInfo(2,  "/api/v1/phase2/publish?count=N","Round-robin across WorkerA + WorkerB"),
            new PhaseInfo(3,  "/api/v1/phase3/submit",         "Manual ack, prefetch=1, retry-once"),
            new PhaseInfo(4,  "/api/v1/phase4/notify",         "Fanout — email/sms/push"),
            new PhaseInfo(5,  "/api/v1/phase5/log",            "Direct exchange — info/warning/error"),
            new PhaseInfo(6,  "/api/v1/phase6/publish",        "Topic exchange — order.# / *.payment.* / #"),
            new PhaseInfo(7,  "/api/v1/phase7/publish",        "DLQ via x-dead-letter-exchange"),
            new PhaseInfo(8,  "/api/v1/phase8/send",           "Retry + exponential backoff -> DLQ"),
            new PhaseInfo(9,  "/api/v1/phase9/persistent",     "Persistence (durable queue + delivery_mode=2)"),
            new PhaseInfo(10, "/api/v1/orders",                "Mini system: Order -> Payment -> Notification")
        );
    }

    private record PhaseInfo(int n, String endpoint, String summary) {}
}
