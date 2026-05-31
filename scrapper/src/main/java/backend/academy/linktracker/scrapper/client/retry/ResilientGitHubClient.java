package backend.academy.linktracker.scrapper.client.retry;

import backend.academy.linktracker.scrapper.client.GitHubClient;
import backend.academy.linktracker.scrapper.client.LinkChecker;
import io.github.resilience4j.circuitbreaker.CircuitBreaker;
import io.github.resilience4j.circuitbreaker.CircuitBreakerRegistry;
import io.github.resilience4j.retry.Retry;
import io.github.resilience4j.retry.RetryRegistry;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.context.annotation.Primary;
import org.springframework.stereotype.Component;

import java.sql.Timestamp;
import java.util.function.Supplier;

@Primary
@Component
public class ResilientGitHubClient implements LinkChecker {

    private static final Logger log = LoggerFactory.getLogger(ResilientGitHubClient.class);
    private final GitHubClient delegate;
    private final CircuitBreaker circuitBreaker;
    private final Retry retry;

    public ResilientGitHubClient(GitHubClient delegate,
                                 CircuitBreakerRegistry circuitBreakerRegistry,
                                 RetryRegistry retryRegistry) {
        this.delegate = delegate;
        this.circuitBreaker = circuitBreakerRegistry.circuitBreaker("githubClient");
        this.retry = retryRegistry.retry("githubClient");
    }

    @Override
    public boolean supports(String url) {
        return delegate.supports(url);
    }

    @Override
    public Timestamp fetchLastUpdated(String url) {
        Supplier<Timestamp> decorated = CircuitBreaker.decorateSupplier(
            circuitBreaker,
            Retry.decorateSupplier(retry, () -> delegate.fetchLastUpdated(url))
        );
        try {
            return decorated.get();
        } catch (Exception e) {
            log.warn("Fallback triggered for {} after retries and circuit breaker: {}", url, e.getMessage());
            return null;
        }
    }
}
