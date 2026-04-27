package com.learning.rabbitmq.common;

/**
 * Tiny ANSI-color helper used by every producer/consumer so the IntelliJ console
 * (and any normal terminal) shows a structured, colour-coded trace of:
 *   HTTP IN  ->  VALIDATE  ->  PRODUCER  ->  PUBLISH  ->  AMQP frame
 *                                                          |
 *                              DELIVER -> HANDLER -> PROCESS -> ACK
 *
 * Every "tag" method below returns a short coloured prefix (e.g. "HTTP IN").
 * Compose them in <code>log.info(tag + "...", args);</code>.
 *
 * Requires <code>spring.output.ansi.enabled=ALWAYS</code> in application.yml so
 * Spring Boot's logging pattern doesn't strip the codes when it can't detect a TTY
 * (e.g. when run from a Maven plugin).
 */
public final class LogPainter {
    private LogPainter() {}

    // ESC = 
    public static final String RESET   = "[0m";
    public static final String BOLD    = "[1m";
    public static final String DIM     = "[2m";

    public static final String BLACK   = "[30m";
    public static final String RED     = "[31m";
    public static final String GREEN   = "[32m";
    public static final String YELLOW  = "[33m";
    public static final String BLUE    = "[34m";
    public static final String MAGENTA = "[35m";
    public static final String CYAN    = "[36m";
    public static final String WHITE   = "[37m";

    public static String c(String color, String s) { return color + s + RESET; }
    public static String bold(String s)            { return BOLD + s + RESET; }
    public static String dim(String s)             { return DIM + s + RESET; }

    /** Phase tag, fixed-width and color-coded so eyes can group log lines fast. */
    public static String phase(int n) {
        String label = String.format("[Phase %2d]", n);
        return switch (n) {
            case 1  -> c(BOLD + CYAN,    label);
            case 2  -> c(BOLD + BLUE,    label);
            case 3  -> c(BOLD + MAGENTA, label);
            case 4  -> c(BOLD + GREEN,   label);
            case 5  -> c(BOLD + YELLOW,  label);
            case 6  -> c(BOLD + CYAN,    label);
            case 7  -> c(BOLD + RED,     label);
            case 8  -> c(BOLD + MAGENTA, label);
            case 9  -> c(BOLD + GREEN,   label);
            case 10 -> c(BOLD + BLUE,    label);
            default -> label;
        };
    }

    // Semantic event tags. Color = role, not phase.
    public static String httpIn()    { return c(BOLD + CYAN,    "[HTTP IN ]"); }
    public static String httpOut()   { return c(BOLD + CYAN,    "[HTTP OUT]"); }
    public static String validate()  { return c(BOLD + YELLOW,  "[VALIDATE]"); }
    public static String producer()  { return c(BOLD + BLUE,    "[PRODUCER]"); }
    public static String build()     { return c(BLUE,           "[BUILD   ]"); }
    public static String publish()   { return c(BOLD + BLUE,    "[PUBLISH ]"); }
    public static String route()     { return c(BLUE,           "[ROUTE   ]"); }
    public static String deliver()   { return c(BOLD + GREEN,   "[DELIVER ]"); }
    public static String handler()   { return c(BOLD + GREEN,   "[HANDLER ]"); }
    public static String process()   { return c(GREEN,          "[PROCESS ]"); }
    public static String ack()       { return c(BOLD + GREEN,   "[ACK     ]"); }
    public static String nack()      { return c(BOLD + YELLOW,  "[NACK    ]"); }
    public static String fail()      { return c(BOLD + RED,     "[FAIL    ]"); }
    public static String dlq()       { return c(BOLD + MAGENTA, "[DLQ     ]"); }
    public static String retry()     { return c(BOLD + YELLOW,  "[RETRY   ]"); }
    public static String startup()   { return c(BOLD + CYAN,    "[STARTUP ]"); }
    public static String done()      { return c(BOLD + GREEN,   "[DONE    ]"); }
    public static String warn()      { return c(BOLD + YELLOW,  "[WARN    ]"); }
    public static String trace()     { return c(DIM + WHITE,    "[TRACE   ]"); }
}
