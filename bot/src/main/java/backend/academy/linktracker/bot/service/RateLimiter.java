package backend.academy.linktracker.bot.service;

import java.time.Duration;
import java.time.Instant;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

@Component
public class RateLimiter {

    private final int maxRequestsPerMinute;
    private final Map<Long, UserRequestInfo> requests = new ConcurrentHashMap<>();

    public RateLimiter(@Value("${app.resilience.rate-limit.requests-per-minute:10}") int maxRequestsPerMinute) {
        this.maxRequestsPerMinute = maxRequestsPerMinute;
    }

    public boolean tryAcquire(Long userId) {
        UserRequestInfo info = requests.computeIfAbsent(userId, k -> new UserRequestInfo());
        synchronized (info) {
            Instant now = Instant.now();
            if (info.reset.isBefore(now)) {
                info.count = 0;
                info.reset = now.plus(Duration.ofMinutes(1));
            }
            if (info.count < maxRequestsPerMinute) {
                info.count++;
                return true;
            }
            return false;
        }
    }

    private static class UserRequestInfo {
        int count = 0;
        Instant reset = Instant.now().plus(Duration.ofMinutes(1));
    }
}
