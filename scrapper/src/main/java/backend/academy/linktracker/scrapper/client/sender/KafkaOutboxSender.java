package backend.academy.linktracker.scrapper.client.sender;

import backend.academy.linktracker.scrapper.dto.request.LinkUpdateRequest;
import backend.academy.linktracker.scrapper.orm.entity.OutboxEntity;
import backend.academy.linktracker.scrapper.repository.OutboxRepository;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.sql.Timestamp;
import java.time.Instant;
import lombok.RequiredArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

@Component
@RequiredArgsConstructor
@ConditionalOnProperty(name = "app.notification.mode", havingValue = "kafka-outbox", matchIfMissing = true)
public class KafkaOutboxSender implements NotificationSender {

    private final OutboxRepository outboxRepository;
    private final ObjectMapper objectMapper;
    private static final Logger log = LoggerFactory.getLogger(KafkaOutboxSender.class);

    @Override
    @Transactional
    public void send(LinkUpdateRequest update) {
        try {
            String payload = objectMapper.writeValueAsString(update);
            OutboxEntity outbox = new OutboxEntity();
            outbox.setAggregateType("LinkUpdate");
            outbox.setAggregateId(String.valueOf(update.id()));
            outbox.setEventType("LINK_UPDATED");
            outbox.setPayload(payload);
            outbox.setCreatedAt(Timestamp.from(Instant.now()));
            outboxRepository.save(outbox);
        } catch (Exception e) {
            log.error("Failed to save outbox event for update id={}. Event will be lost.", update.id(), e);
        }
    }
}
