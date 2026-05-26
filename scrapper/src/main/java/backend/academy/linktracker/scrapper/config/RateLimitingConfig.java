package backend.academy.linktracker.scrapper.config;

import io.github.resilience4j.ratelimiter.RateLimiter;
import io.github.resilience4j.ratelimiter.RateLimiterConfig;
import io.github.resilience4j.ratelimiter.RateLimiterRegistry;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import java.time.Duration;

@Configuration
public class RateLimitingConfig {

    @Bean
    public RateLimiter apiRateLimiter(RateLimiterRegistry registry,
                                      @Value("${app.resilience.ratelimiter.limit-for-period:10}") int limit,
                                      @Value("${app.resilience.ratelimiter.limit-refresh-period:1s}") Duration period,
                                      @Value("${app.resilience.ratelimiter.timeout-duration:500ms}") Duration timeout) {
        RateLimiterConfig config = RateLimiterConfig.custom()
            .limitForPeriod(limit)
            .limitRefreshPeriod(period)
            .timeoutDuration(timeout)
            .build();
        return registry.rateLimiter("apiRateLimiter", config);
    }
}
