package backend.academy.linktracker.scrapper.scheduler;

import backend.academy.linktracker.scrapper.client.BotClient;
import backend.academy.linktracker.scrapper.client.LinkChecker;
import backend.academy.linktracker.scrapper.dto.request.LinkUpdateRequest;
import backend.academy.linktracker.scrapper.model.Link;
import backend.academy.linktracker.scrapper.model.Subscription;
import backend.academy.linktracker.scrapper.repository.SubscriptionRepository;
import backend.academy.linktracker.scrapper.service.LinkService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.time.OffsetDateTime;
import java.util.Collection;
import java.util.List;
import java.util.stream.Collectors;

@Component
public class LinkUpdaterScheduler {
    private static final Logger log = LoggerFactory.getLogger(LinkUpdaterScheduler.class);
    private final LinkService linkService;
    private final SubscriptionRepository subscriptionRepository;
    private final BotClient botClient;
    private final List<LinkChecker> linkCheckers;

    public LinkUpdaterScheduler(LinkService linkService,
                                SubscriptionRepository subscriptionRepository,
                                BotClient botClient,
                                List<LinkChecker> linkCheckers) {
        this.linkService = linkService;
        this.subscriptionRepository = subscriptionRepository;
        this.botClient = botClient;
        this.linkCheckers = linkCheckers;
    }

    @Scheduled(fixedDelayString = "${app.scheduler.interval}")
    public void update() {
        log.info("Starting link update check");
        Collection<Link> allLinks = linkService.getAllLinks();

        for (Link link : allLinks) {
            try {
                OffsetDateTime lastUpdated = fetchLastUpdated(link.getUrl());
                if (lastUpdated != null && lastUpdated.isAfter(link.getLastUpdated())) {
                    notifySubscribers(link);
                    link.setLastUpdated(lastUpdated);
                }
            } catch (Exception e) {
                log.error("Failed to check link: {}", link.getUrl(), e);
            }
        }
    }

    private OffsetDateTime fetchLastUpdated(String url) {
        for (LinkChecker checker : linkCheckers) {
            if (checker.supports(url)) {
                return checker.fetchLastUpdated(url);
            }
        }
        return null;
    }

    private void notifySubscribers(Link link) {
        List<Long> chatIds = subscriptionRepository.findByLink(link).stream()
            .map(Subscription::getChatId)
            .collect(Collectors.toList());

        if (!chatIds.isEmpty()) {
            LinkUpdateRequest update = new LinkUpdateRequest(
                link.getId(),
                link.getUrl(),
                "Обнаружено обновление",
                chatIds
            );
            botClient.sendUpdate(update);
        }
    }
}
