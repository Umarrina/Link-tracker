package backend.academy.linktracker.scrapper.client.sender;

import backend.academy.linktracker.scrapper.dto.request.LinkUpdateRequest;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Component;

@Slf4j
@Component
@ConditionalOnProperty(name = "app.notification.mode", havingValue = "kafka")
@RequiredArgsConstructor
public class KafkaNotificationSender implements NotificationSender {

    private final KafkaTemplate<String, String> kafkaTemplate;
    private final ObjectMapper objectMapper;

    @Value("${app.kafka.topic.notifications}")
    private String topic;

    @Override
    public void send(LinkUpdateRequest update) {
        try {
            String json = objectMapper.writeValueAsString(update);
            kafkaTemplate.send(topic, String.valueOf(update.id()), json).get();
            log.info("Sent update to Kafka: id={}", update.id());
        } catch (Exception e) {
            log.error("Failed to send update to Kafka", e);
            throw new RuntimeException(e);
        }
    }
}
