package backend.academy.linktracker.scrapper.scheduler;

import backend.academy.linktracker.avro.LinkUpdateEvent;
import backend.academy.linktracker.scrapper.dto.request.LinkUpdateRequest;
import backend.academy.linktracker.scrapper.orm.entity.OutboxEntity;
import backend.academy.linktracker.scrapper.repository.OutboxRepository;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.scheduling.annotation.EnableScheduling;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

@Component
@RequiredArgsConstructor
@EnableScheduling
public class OutboxRelay {
    private static final Logger log = LoggerFactory.getLogger(OutboxRelay.class);
    private final OutboxRepository outboxRepository;
    private final KafkaTemplate<String, LinkUpdateEvent> kafkaTemplate;
    private final ObjectMapper objectMapper;
    private final String topic = "link-updates";

    @Scheduled(fixedDelay = 5000)
    @Transactional
    public void relayOutbox() {
        List<OutboxEntity> events = outboxRepository.findByProcessedAtIsNullOrderByCreatedAtAsc();
        for (OutboxEntity event : events) {
            try {
                LinkUpdateRequest update = objectMapper.readValue(event.getPayload(), LinkUpdateRequest.class);
                LinkUpdateEvent avroEvent = LinkUpdateEvent.newBuilder()
                        .setId(update.id())
                        .setUrl(update.url())
                        .setDescription(update.description())
                        .setTgChatIds(update.tgChatIds())
                        .build();

                kafkaTemplate
                        .send(topic, String.valueOf(update.id()), avroEvent)
                        .whenComplete((result, ex) -> {
                            if (ex == null) {
                                outboxRepository.markAsProcessed(event.getId());
                                log.info("Outbox event {} sent to Kafka", event.getId());
                            } else {
                                log.error("Failed to send outbox event {}", event.getId(), ex);
                                event.setRetryCount(event.getRetryCount() + 1);
                                if (event.getRetryCount() > 10) {
                                    log.error("Outbox event {} exceeded retry limit", event.getId());
                                } else {
                                    outboxRepository.save(event);
                                }
                            }
                        });
            } catch (Exception e) {
                log.error("Failed to serialize outbox event {}", event.getId(), e);
                event.setRetryCount(event.getRetryCount() + 1);
                if (event.getRetryCount() > 10) {
                    log.error("Outbox event {} exceeded retry limit", event.getId());
                } else {
                    outboxRepository.save(event);
                }
            }
        }
    }
}
