package backend.academy.linktracker.scrapper.client.sender;

import java.time.Duration;
import java.time.Instant;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.function.Supplier;
import lombok.extern.slf4j.Slf4j;

@Slf4j
public class CircuitBreaker {
    public enum State {
        CLOSED,
        OPEN,
        HALF_OPEN
    }

    private final int failureThreshold;
    private final Duration waitDuration;
    private final int halfOpenMaxCalls;
    private final AtomicInteger failureCount = new AtomicInteger(0);
    private final AtomicInteger halfOpenSuccessCount = new AtomicInteger(0);
    private volatile State state = State.CLOSED;
    private volatile Instant openTime = null;

    public CircuitBreaker(int failureThreshold, Duration waitDuration, int halfOpenMaxCalls) {
        this.failureThreshold = failureThreshold;
        this.waitDuration = waitDuration;
        this.halfOpenMaxCalls = halfOpenMaxCalls;
    }

    public synchronized <T> T execute(Supplier<T> supplier) throws Exception {
        if (state == State.OPEN) {
            if (Duration.between(openTime, Instant.now()).compareTo(waitDuration) >= 0) {
                state = State.HALF_OPEN;
                halfOpenSuccessCount.set(0);
                log.info("Circuit breaker transitioned from OPEN to HALF_OPEN");
            } else {
                throw new CircuitBreakerOpenException("Circuit breaker is OPEN");
            }
        }

        try {
            T result = supplier.get();
            if (state == State.HALF_OPEN) {
                int successes = halfOpenSuccessCount.incrementAndGet();
                if (successes >= halfOpenMaxCalls) {
                    state = State.CLOSED;
                    failureCount.set(0);
                    log.info("Circuit breaker transitioned from HALF_OPEN to CLOSED");
                }
            }
            return result;
        } catch (Exception e) {
            if (state == State.CLOSED) {
                int fails = failureCount.incrementAndGet();
                if (fails >= failureThreshold) {
                    state = State.OPEN;
                    openTime = Instant.now();
                    log.warn("Circuit breaker transitioned from CLOSED to OPEN");
                }
            } else if (state == State.HALF_OPEN) {
                state = State.OPEN;
                openTime = Instant.now();
                log.warn("Circuit breaker transitioned from HALF_OPEN to OPEN (failed test call)");
            }
            throw e;
        }
    }

    public static class CircuitBreakerOpenException extends RuntimeException {
        public CircuitBreakerOpenException(String message) {
            super(message);
        }
    }
}
