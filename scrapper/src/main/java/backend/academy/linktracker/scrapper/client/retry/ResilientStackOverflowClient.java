package backend.academy.linktracker.scrapper.client.retry;

import backend.academy.linktracker.scrapper.client.LinkChecker;
import backend.academy.linktracker.scrapper.client.StackOverflowClient;
import io.github.resilience4j.circuitbreaker.CircuitBreaker;
import io.github.resilience4j.retry.Retry;
import org.springframework.stereotype.Component;
import java.sql.Timestamp;

@Component
public class ResilientStackOverflowClient implements LinkChecker {

    private final StackOverflowClient delegate;
    private final CircuitBreaker circuitBreaker;
    private final Retry retry;

    public ResilientStackOverflowClient(StackOverflowClient delegate,
                                        CircuitBreaker stackoverflowCircuitBreaker,
                                        Retry stackoverflowRetry) {
        this.delegate = delegate;
        this.circuitBreaker = stackoverflowCircuitBreaker;
        this.retry = stackoverflowRetry;
    }

    @Override
    public boolean supports(String url) {
        return delegate.supports(url);
    }

    @Override
    public Timestamp fetchLastUpdated(String url) {
        var supplier = CircuitBreaker.decorateSupplier(
            circuitBreaker,
            Retry.decorateSupplier(retry, () -> delegate.fetchLastUpdated(url))
        );
        return supplier.get();
    }
}
