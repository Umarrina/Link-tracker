package backend.academy.linktracker.scrapper.client.retry;

import backend.academy.linktracker.scrapper.client.GitHubClient;
import backend.academy.linktracker.scrapper.client.LinkChecker;
import io.github.resilience4j.circuitbreaker.CircuitBreaker;
import io.github.resilience4j.retry.Retry;
import org.springframework.stereotype.Component;
import java.sql.Timestamp;
import java.util.function.Supplier;

@Component
public class ResilientGitHubClient implements LinkChecker {

    private final GitHubClient delegate;
    private final CircuitBreaker circuitBreaker;
    private final Retry retry;

    public ResilientGitHubClient(GitHubClient delegate,
                                 CircuitBreaker githubCircuitBreaker,
                                 Retry githubRetry) {
        this.delegate = delegate;
        this.circuitBreaker = githubCircuitBreaker;
        this.retry = githubRetry;
    }

    @Override
    public boolean supports(String url) {
        return delegate.supports(url);
    }

    @Override
    public Timestamp fetchLastUpdated(String url) {
        Supplier<Timestamp> decoratedSupplier = CircuitBreaker.decorateSupplier(
            circuitBreaker,
            Retry.decorateSupplier(retry, () -> delegate.fetchLastUpdated(url))
        );
        return decoratedSupplier.get();
    }
}
