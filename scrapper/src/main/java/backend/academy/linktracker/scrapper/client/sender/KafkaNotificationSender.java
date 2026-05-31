package backend.academy.linktracker.scrapper.client.sender;

import backend.academy.linktracker.scrapper.dto.request.LinkUpdateRequest;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
@ConditionalOnProperty(name = "app.notification.mode", havingValue = "kafka")
public class KafkaNotificationSender implements NotificationSender {

    private static final Logger log = LoggerFactory.getLogger(KafkaNotificationSender.class);
    private final KafkaTemplate<String, String> kafkaTemplate;
    private final ObjectMapper objectMapper;
    private final String topic = "link-updates";

    @Override
    public void send(LinkUpdateRequest update) {
        try {
            String json = objectMapper.writeValueAsString(update);
            String key = String.valueOf(update.id());
            kafkaTemplate.send(topic, key, json).whenComplete((result, ex) -> {
                if (ex != null) {
                    log.error("Failed to send update to Kafka: id={}, url={}", update.id(), update.url(), ex);
                } else {
                    log.info(
                            "Update sent to Kafka: topic={}, offset={}, key={}",
                            result.getRecordMetadata().topic(),
                            result.getRecordMetadata().offset(),
                            key);
                }
            });
        } catch (Exception e) {
            log.error("Serialization error for update id={}", update.id(), e);
        }
    }
}
