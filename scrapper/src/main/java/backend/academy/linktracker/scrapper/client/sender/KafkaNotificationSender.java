package backend.academy.linktracker.scrapper.client.sender;

import backend.academy.linktracker.scrapper.dto.request.LinkUpdateRequest;
import com.google.common.util.concurrent.ListenableFuture;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.kafka.support.SendResult;
import org.springframework.stereotype.Component;
import java.util.concurrent.CompletableFuture;

@Component
@ConditionalOnProperty(name = "app.notification.mode", havingValue = "kafka")
public class KafkaNotificationSender implements NotificationSender {
    private static final Logger log = LoggerFactory.getLogger(KafkaNotificationSender.class);
    private final KafkaTemplate<String, LinkUpdateRequest> kafkaTemplate;
    private final String topic;

    public KafkaNotificationSender(
            KafkaTemplate<String, LinkUpdateRequest> kafkaTemplate,
            @Value("${app.kafka.topic.notifications}") String topic) {
        this.kafkaTemplate = kafkaTemplate;
        this.topic = topic;
    }

    @Override
    public void send(LinkUpdateRequest update) {
        String key = String.valueOf(update.id());
        CompletableFuture<SendResult<String, LinkUpdateRequest>> future = kafkaTemplate.send(topic, key, update);
        future.whenComplete((result, ex) -> {
            if (ex != null) {
                log.error("Failed to send update to Kafka: url={}, key={}", update.url(), key, ex);
            } else {
                log.info("Update sent to Kafka: topic={}, offset={}, key={}",
                    result.getRecordMetadata().topic(),
                    result.getRecordMetadata().offset(),
                    key);
            }
        });
    }
}
