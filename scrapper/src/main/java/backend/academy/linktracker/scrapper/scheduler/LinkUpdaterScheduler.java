package backend.academy.linktracker.scrapper.scheduler;

import backend.academy.linktracker.scrapper.client.BotClient;
import backend.academy.linktracker.scrapper.client.LinkChecker;
import backend.academy.linktracker.scrapper.client.LinkCheckerWrapper;
import backend.academy.linktracker.scrapper.dto.request.LinkUpdateRequest;
import backend.academy.linktracker.scrapper.model.Link;
import backend.academy.linktracker.scrapper.model.Subscription;
import backend.academy.linktracker.scrapper.repository.RepositoryFacade;
import backend.academy.linktracker.scrapper.service.LinkService;
import java.sql.Timestamp;
import java.util.Collection;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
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
        int pageSize = 100;
        int pageNumber = 0;
        boolean hasNext = true;
        log.info("Starting link update check");

        while (hasNext) {
            Pageable pageable =
                    PageRequest.of(pageNumber, pageSize, Sort.by("id").ascending());
            Collection<Link> linksPage = linkService.getAllLinks(pageable);
            if (linksPage.isEmpty()) {
                break;
            }

            List<Long> linkIds = linksPage.stream().map(Link::getId).collect(Collectors.toList());
            Map<Long, List<Subscription>> subscriptionsMap = repositoryFacade.findSubscriptionsByLinkIds(linkIds);

            for (Link link : linksPage) {
                try {
                    Timestamp lastUpdated = fetchLastUpdated(link.getUrl());
                    if (lastUpdated != null && lastUpdated.after(link.getLastUpdated())) {
                        List<Subscription> subs = subscriptionsMap.getOrDefault(link.getId(), Collections.emptyList());
                        notifySubscribers(link, subs);
                        link.setLastUpdated(lastUpdated);
                        linkService.updateLastUpdated(link);
                    }
                } catch (Exception e) {
                    log.error("Failed to check link: {}", link.getUrl(), e);
                }
            }
            pageNumber++;
            hasNext = linksPage.size() == pageSize;
        }
    }

    private Timestamp fetchLastUpdated(String url) {
        for (LinkChecker checker : linkCheckerWrapper.getAll()) {
            if (checker.supports(url)) {
                return checker.fetchLastUpdated(url);
            }
        }
        return null;
    }

    private void notifySubscribers(Link link, List<Subscription> subscriptions) {
        List<Long> chatIds = subscriptions.stream().map(Subscription::getChatId).collect(Collectors.toList());

        if (!chatIds.isEmpty()) {
            LinkUpdateRequest update =
                    new LinkUpdateRequest(link.getId(), link.getUrl(), "Обнаружено обновление", chatIds);
            botClient.sendUpdate(update);
        }
    }
}
