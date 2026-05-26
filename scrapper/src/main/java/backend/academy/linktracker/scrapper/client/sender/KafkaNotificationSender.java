package backend.academy.linktracker.scrapper.client.sender;

import backend.academy.linktracker.avro.LinkUpdateEvent;
import backend.academy.linktracker.scrapper.dto.request.LinkUpdateRequest;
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

    private final KafkaTemplate<String, LinkUpdateEvent> kafkaTemplate;
    private final String topic = "link-updates";

    @Override
    public void send(LinkUpdateRequest update) {
        LinkUpdateEvent event = LinkUpdateEvent.newBuilder()
                .setId(update.id())
                .setUrl(update.url())
                .setDescription(update.description())
                .setTgChatIds(update.tgChatIds())
                .build();
        String key = String.valueOf(update.id());
        kafkaTemplate.send(topic, key, event).whenComplete((result, ex) -> {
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
    }
}
