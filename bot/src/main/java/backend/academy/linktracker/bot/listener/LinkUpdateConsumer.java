package backend.academy.linktracker.bot.listener;

import backend.academy.linktracker.avro.LinkUpdateEvent;
import backend.academy.linktracker.bot.dto.LinkUpdate;
import backend.academy.linktracker.bot.service.UpdateService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

@Component
public class LinkUpdateConsumer {

    private static final Logger log = LoggerFactory.getLogger(LinkUpdateConsumer.class);
    private final UpdateService updateService;

    public LinkUpdateConsumer(UpdateService updateService) {
        this.updateService = updateService;
    }

    @KafkaListener(topics = "${app.kafka.topic.notifications}", groupId = "${spring.kafka.consumer.group-id}")
    public void consume(LinkUpdateEvent avroEvent) {
        log.info("Received Avro update: id={}, url={}", avroEvent.getId(), avroEvent.getUrl());
        LinkUpdate update = new LinkUpdate(
                avroEvent.getId(),
                avroEvent.getUrl().toString(),
                avroEvent.getDescription().toString(),
                avroEvent.getTgChatIds());
        updateService.processUpdate(update);
    }
}
