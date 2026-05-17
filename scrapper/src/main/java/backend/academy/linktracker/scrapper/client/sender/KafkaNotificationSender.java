package backend.academy.linktracker.scrapper.client.sender;

import backend.academy.linktracker.scrapper.dto.request.LinkUpdateRequest;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Component;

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
    public void send(LinkUpdateRequest linkUpdateRequest) {
        kafkaTemplate.send(topic, linkUpdateRequest);
        log.info("Sent link update request to topic: " + topic + " id = " + linkUpdateRequest.id());
    }
}
