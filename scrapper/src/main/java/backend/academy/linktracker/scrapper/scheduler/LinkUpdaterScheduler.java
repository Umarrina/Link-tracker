package backend.academy.linktracker.scrapper.scheduler;

import backend.academy.linktracker.scrapper.client.BotClient;
import backend.academy.linktracker.scrapper.client.LinkCheckerWrapper;
import backend.academy.linktracker.scrapper.dto.request.LinkUpdateRequest;
import backend.academy.linktracker.scrapper.model.Link;
import backend.academy.linktracker.scrapper.model.Subscription;
import backend.academy.linktracker.scrapper.repository.RepositoryFacade;
import backend.academy.linktracker.scrapper.service.LinkService;
import java.time.OffsetDateTime;
import java.util.Collection;
import java.util.List;
import java.util.stream.Collectors;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

@Component
public class LinkUpdaterScheduler {
    private static final Logger log = LoggerFactory.getLogger(LinkUpdaterScheduler.class);
    private final LinkService linkService;
    private final RepositoryFacade repositoryFacade;
    private final BotClient botClient;
    private final LinkCheckerWrapper linkCheckerWrapper;

    public LinkUpdaterScheduler(
            LinkService linkService,
            RepositoryFacade repositoryFacade,
            BotClient botClient,
            LinkCheckerWrapper linkCheckerWrapper) {
        this.linkService = linkService;
        this.repositoryFacade = repositoryFacade;
        this.botClient = botClient;
        this.linkCheckerWrapper = linkCheckerWrapper;
    }

    @Scheduled(fixedDelayString = "${app.scheduler.interval}")
    public void update() {
        log.info("Starting link update check");
        Collection<Link> allLinks = linkService.getAllLinks();

        for (Link link : allLinks) {
            try {
                OffsetDateTime lastUpdated = fetchLastUpdated(link.getUrl());
                log.info(
                        "Link {}: current stored date = {}, new date from API = {}",
                        link.getUrl(),
                        link.getLastUpdated(),
                        lastUpdated);
                if (lastUpdated != null
                        && link.getLastUpdated() != null
                        && lastUpdated.isAfter(link.getLastUpdated())) {
                    notifySubscribers(link);
                    link.setLastUpdated(lastUpdated);
                    linkService.updateLink(link);
                }
            } catch (Exception e) {
                log.error("Failed to check link: {}", link.getUrl(), e);
            }
        }
    }

    private OffsetDateTime fetchLastUpdated(String url) {
        return linkCheckerWrapper.fetchLastUpdated(url);
    }

    private void notifySubscribers(Link link) {
        List<Long> chatIds = repositoryFacade.findByLink(link).stream()
                .map(Subscription::getChatId)
                .collect(Collectors.toList());

        if (!chatIds.isEmpty()) {
            LinkUpdateRequest update =
                    new LinkUpdateRequest(link.getId(), link.getUrl(), "Обнаружено обновление", chatIds);
            botClient.sendUpdate(update);
        }
    }
}
