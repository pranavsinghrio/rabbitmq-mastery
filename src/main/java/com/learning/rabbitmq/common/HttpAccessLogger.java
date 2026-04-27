package com.learning.rabbitmq.common;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;

import static com.learning.rabbitmq.common.LogPainter.*;

/**
 * Logs every HTTP request as it enters and exits the controller layer so the user
 * can see in the console exactly when a request hit the API and how long the
 * synchronous part took. The async part (consumers, retries, etc.) is logged
 * separately by each consumer.
 *
 * Skips /actuator/* and Spring's own static endpoints so the trace stays focused
 * on the real phase API calls.
 */
@Component
public class HttpAccessLogger extends OncePerRequestFilter {

    private static final Logger log = LoggerFactory.getLogger(HttpAccessLogger.class);

    @Override
    protected boolean shouldNotFilter(HttpServletRequest request) {
        String uri = request.getRequestURI();
        return uri.startsWith("/actuator") || uri.startsWith("/error");
    }

    @Override
    protected void doFilterInternal(HttpServletRequest req, HttpServletResponse res, FilterChain chain)
            throws ServletException, IOException {

        long t0 = System.currentTimeMillis();
        String method = req.getMethod();
        String uri    = req.getRequestURI();
        String query  = req.getQueryString();
        String shown  = uri + (query == null ? "" : "?" + query);

        log.info("{}  {}  {}", httpIn(),  c(BOLD, method), c(CYAN, shown));
        try {
            chain.doFilter(req, res);
        } finally {
            long ms = System.currentTimeMillis() - t0;
            int  s  = res.getStatus();
            String statusColor = s >= 500 ? RED : s >= 400 ? YELLOW : GREEN;
            log.info("{}  {}  {}  {}",
                    httpOut(),
                    c(BOLD, method),
                    c(statusColor, s + ""),
                    c(DIM, shown + "   (" + ms + " ms)"));
        }
    }
}
