package backend.academy.linktracker.scrapper.config;

import io.github.resilience4j.circuitbreaker.CircuitBreaker;
import io.github.resilience4j.circuitbreaker.CircuitBreakerConfig;
import io.github.resilience4j.circuitbreaker.CircuitBreakerRegistry;
import io.github.resilience4j.retry.Retry;
import io.github.resilience4j.retry.RetryConfig;
import io.github.resilience4j.retry.RetryRegistry;
import java.io.IOException;
import java.net.SocketTimeoutException;
import java.time.Duration;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.HttpServerErrorException;

@Configuration
public class Resilience4jConfig {

    @Bean
    public CircuitBreaker githubCircuitBreaker(
            CircuitBreakerRegistry registry,
            @Value("${resilience4j.circuitbreaker.instances.githubClient.slidingWindowSize:10}") int windowSize,
            @Value("${resilience4j.circuitbreaker.instances.githubClient.minimumNumberOfCalls:5}") int minCalls,
            @Value("${resilience4j.circuitbreaker.instances.githubClient.failureRateThreshold:50}") float failureRate,
            @Value("${resilience4j.circuitbreaker.instances.githubClient.waitDurationInOpenState:1s}")
                    Duration waitDuration) {
        CircuitBreakerConfig config = CircuitBreakerConfig.custom()
                .slidingWindowSize(windowSize)
                .minimumNumberOfCalls(minCalls)
                .failureRateThreshold(failureRate)
                .waitDurationInOpenState(waitDuration)
                .permittedNumberOfCallsInHalfOpenState(5)
                .build();
        return registry.circuitBreaker("githubClient", config);
    }

    @Bean
    public CircuitBreaker stackoverflowCircuitBreaker(
            CircuitBreakerRegistry registry,
            @Value("${resilience4j.circuitbreaker.instances.stackoverflowClient.failureRateThreshold:50}")
                    float failureRate) {
        CircuitBreakerConfig config = CircuitBreakerConfig.custom()
                .slidingWindowSize(10)
                .minimumNumberOfCalls(5)
                .failureRateThreshold(failureRate)
                .waitDurationInOpenState(Duration.ofSeconds(1))
                .build();
        return registry.circuitBreaker("stackoverflowClient", config);
    }

    @Bean
    public CircuitBreaker httpNotificationCircuitBreaker(CircuitBreakerRegistry registry) {
        CircuitBreakerConfig config = CircuitBreakerConfig.custom()
                .slidingWindowSize(10)
                .minimumNumberOfCalls(5)
                .failureRateThreshold(100)
                .waitDurationInOpenState(Duration.ofSeconds(5))
                .permittedNumberOfCallsInHalfOpenState(3)
                .build();
        return registry.circuitBreaker("httpNotificationSender", config);
    }

    @Bean
    public Retry githubRetry(
            RetryRegistry registry,
            @Value("${resilience4j.retry.instances.githubClient.maxAttempts:3}") int maxAttempts,
            @Value("${resilience4j.retry.instances.githubClient.waitDuration:1s}") Duration waitDuration) {
        RetryConfig config = RetryConfig.custom()
                .maxAttempts(maxAttempts)
                .intervalFunction(interval -> waitDuration.toMillis() * (long) Math.pow(2, interval - 1))
                .retryOnException(e -> (e instanceof HttpServerErrorException)
                        || (e instanceof IOException && !(e instanceof SocketTimeoutException)))
                .ignoreExceptions(HttpClientErrorException.class)
                .build();
        return registry.retry("githubClient", config);
    }

    @Bean
    public Retry stackoverflowRetry(RetryRegistry registry) {
        Duration waitDuration = Duration.ofSeconds(1);
        RetryConfig config = RetryConfig.custom()
                .maxAttempts(3)
                .intervalFunction(interval -> waitDuration.toMillis() * (long) Math.pow(2, interval - 1))
                .retryOnException(e -> (e instanceof HttpServerErrorException)
                        || (e instanceof IOException && !(e instanceof SocketTimeoutException)))
                .ignoreExceptions(HttpClientErrorException.class)
                .build();
        return registry.retry("stackoverflowClient", config);
    }

    @Bean
    public Retry httpNotificationRetry(RetryRegistry registry) {
        RetryConfig config = RetryConfig.custom()
                .maxAttempts(2)
                .waitDuration(Duration.ofMillis(500))
                .retryExceptions(HttpServerErrorException.class, IOException.class)
                .build();
        return registry.retry("httpNotificationSender", config);
    }
}
