package backend.academy.linktracker.scrapper.config;

import io.github.resilience4j.ratelimiter.RateLimiter;
import io.github.resilience4j.ratelimiter.RateLimiterConfig;
import io.github.resilience4j.ratelimiter.RateLimiterRegistry;
import jakarta.servlet.Filter;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.ServletRequest;
import jakarta.servlet.ServletResponse;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.time.Duration;
import java.util.concurrent.ConcurrentHashMap;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.boot.web.servlet.FilterRegistrationBean;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class RateLimitingConfig {

    @Bean
    public RateLimiterConfig rateLimiterConfig(
            @Value("${app.resilience.ratelimiter.limit-for-period:10}") int limit,
            @Value("${app.resilience.ratelimiter.limit-refresh-period:1s}") Duration period,
            @Value("${app.resilience.ratelimiter.timeout-duration:500ms}") Duration timeout) {
        return RateLimiterConfig.custom()
                .limitForPeriod(limit)
                .limitRefreshPeriod(period)
                .timeoutDuration(timeout)
                .build();
    }

    @Bean
    @ConditionalOnProperty(name = "app.resilience.ratelimiter.enabled", havingValue = "true")
    public FilterRegistrationBean<RateLimiterFilter> rateLimiterFilter(
            RateLimiterRegistry registry, RateLimiterConfig config) {
        FilterRegistrationBean<RateLimiterFilter> registration = new FilterRegistrationBean<>();
        registration.setFilter(new RateLimiterFilter(registry, config));
        registration.addUrlPatterns("/links");
        registration.setOrder(1);
        return registration;
    }

    public static class RateLimiterFilter implements Filter {
        private final RateLimiterRegistry registry;
        private final RateLimiterConfig config;
        private final ConcurrentHashMap<String, RateLimiter> limiters = new ConcurrentHashMap<>();

        public RateLimiterFilter(RateLimiterRegistry registry, RateLimiterConfig config) {
            this.registry = registry;
            this.config = config;
        }

        @Override
        public void doFilter(ServletRequest request, ServletResponse response, FilterChain chain)
                throws IOException, ServletException {
            String ip = request.getRemoteAddr();
            RateLimiter rateLimiter = limiters.computeIfAbsent(ip, key -> registry.rateLimiter(key, config));
            if (rateLimiter.acquirePermission()) {
                chain.doFilter(request, response);
            } else {
                ((HttpServletResponse) response).sendError(429, "Too Many Requests");
            }
        }
    }
}
