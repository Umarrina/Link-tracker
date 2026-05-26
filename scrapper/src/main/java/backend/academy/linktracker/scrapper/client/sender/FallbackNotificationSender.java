package backend.academy.linktracker.scrapper.client.sender;

import backend.academy.linktracker.scrapper.dto.request.LinkUpdateRequest;
import io.github.resilience4j.circuitbreaker.CircuitBreaker;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;
import java.util.concurrent.TimeUnit;

@Component
@ConditionalOnProperty(name = "app.notification.mode", havingValue = "http")
public class FallbackNotificationSender implements NotificationSender {

    private static final Logger log = LoggerFactory.getLogger(FallbackNotificationSender.class);

    private final HttpNotificationSender httpSender;
    private final KafkaNotificationSender kafkaSender;
    private final CircuitBreaker circuitBreaker;

    public FallbackNotificationSender(HttpNotificationSender httpSender,
                                      KafkaNotificationSender kafkaSender,
                                      CircuitBreaker httpNotificationCircuitBreaker) {
        this.httpSender = httpSender;
        this.kafkaSender = kafkaSender;
        this.circuitBreaker = httpNotificationCircuitBreaker;
    }

    @Override
    public void send(LinkUpdateRequest update) {
        if (circuitBreaker.getState() == CircuitBreaker.State.OPEN) {
            log.warn("HTTP sender circuit is OPEN, falling back to Kafka for update {}", update.id());
            kafkaSender.send(update);
            return;
        }

        try {
            httpSender.send(update);
        } catch (Exception e) {
            log.error("HTTP send failed, using Kafka fallback", e);
            circuitBreaker.onError(0, TimeUnit.MILLISECONDS, e);
            kafkaSender.send(update);
        }
    }
}
