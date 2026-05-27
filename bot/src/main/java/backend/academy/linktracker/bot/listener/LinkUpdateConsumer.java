package backend.academy.linktracker.bot.listener;

import backend.academy.linktracker.bot.dto.LinkUpdate;
import backend.academy.linktracker.bot.service.UpdateService;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

@Component
public class LinkUpdateConsumer {

    private static final Logger log = LoggerFactory.getLogger(LinkUpdateConsumer.class);
    private final UpdateService updateService;
    private final ObjectMapper objectMapper;

    public LinkUpdateConsumer(UpdateService updateService, ObjectMapper objectMapper) {
        this.updateService = updateService;
        this.objectMapper = objectMapper;
    }

    @KafkaListener(topics = "${app.kafka.topic.notifications}", groupId = "${spring.kafka.consumer.group-id}")
    public void consume(String message) {
        try {
            LinkUpdate update = objectMapper.readValue(message, LinkUpdate.class);
            log.info("Received update: id={}, url={}", update.id(), update.url());
            updateService.processUpdate(update);
        } catch (Exception e) {
            log.error("Failed to process message: {}", message, e);
            throw new RuntimeException(e);
        }
    }
}
