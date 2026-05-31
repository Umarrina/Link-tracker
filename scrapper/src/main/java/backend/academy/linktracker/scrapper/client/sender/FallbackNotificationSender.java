package backend.academy.linktracker.scrapper.client.sender;

import backend.academy.linktracker.scrapper.dto.request.LinkUpdateRequest;
import java.util.Optional;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.context.annotation.Primary;
import org.springframework.stereotype.Component;

@Primary
@Component
@ConditionalOnProperty(name = "app.notification.mode", havingValue = "http")
public class FallbackNotificationSender implements NotificationSender {

    private static final Logger log = LoggerFactory.getLogger(FallbackNotificationSender.class);

    private final HttpNotificationSender httpSender;
    private final Optional<KafkaNotificationSender> kafkaSender;
    private final CircuitBreaker circuitBreaker;

    public FallbackNotificationSender(
            HttpNotificationSender httpSender, Optional<KafkaNotificationSender> kafkaSender) {
        this.httpSender = httpSender;
        this.kafkaSender = kafkaSender;
        this.circuitBreaker = new CircuitBreaker(5, java.time.Duration.ofSeconds(5), 3);
    }

    @Override
    public void send(LinkUpdateRequest update) {
        try {
            circuitBreaker.execute(() -> {
                httpSender.send(update);
                return null;
            });
        } catch (CircuitBreaker.CircuitBreakerOpenException e) {
            log.warn("HTTP sender circuit is OPEN, falling back to Kafka for update {}", update.id());
            kafkaSender.ifPresent(k -> k.send(update));
        } catch (Exception e) {
            log.error("HTTP send failed for update {}", update.id(), e);
            kafkaSender.ifPresent(k -> k.send(update));
        }
    }
}
