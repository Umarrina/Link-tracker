package backend.academy.linktracker.bot.listener;

import backend.academy.linktracker.bot.dto.LinkUpdate;
import backend.academy.linktracker.bot.dto.LinkUpdateService;
import backend.academy.linktracker.bot.service.UpdateService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class LinkUpdateConsumer {
    private static final Logger log = LoggerFactory.getLogger(LinkUpdateConsumer.class);
    private final UpdateService updateService;

    public LinkUpdateConsumer(UpdateService updateService) {
        this.updateService = updateService;
    }

    public void consume(LinkUpdate update) {
        log.info("Received update from Kafka: id={}, url={}", update.id(), update.url());
        updateService.processUpdate(new LinkUpdateService(update));
    }
}
