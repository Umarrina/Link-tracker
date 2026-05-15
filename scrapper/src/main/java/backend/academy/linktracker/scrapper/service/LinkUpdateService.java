package backend.academy.linktracker.scrapper.service;

import backend.academy.linktracker.scrapper.client.BotClient;
import backend.academy.linktracker.scrapper.client.LinkCheckerWrapper;
import backend.academy.linktracker.scrapper.dto.request.LinkUpdateRequest;
import backend.academy.linktracker.scrapper.model.Link;
import backend.academy.linktracker.scrapper.model.Subscription;
import backend.academy.linktracker.scrapper.model.UpdateEvent;
import backend.academy.linktracker.scrapper.repository.RepositoryFacade;
import java.sql.Timestamp;
import java.util.List;
import java.util.stream.Collectors;
import backend.academy.linktracker.scrapper.updater.LinkUpdateFetcher;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

@Service
public class LinkUpdateService {

    private static final Logger log = LoggerFactory.getLogger(LinkUpdateService.class);

    private final LinkCheckerWrapper linkCheckerWrapper;
    private final List<LinkUpdateFetcher> updateFetchers;
    private final BotClient botClient;
    private final RepositoryFacade repositoryFacade;

    public LinkUpdateService(LinkCheckerWrapper linkCheckerWrapper,
                             List<LinkUpdateFetcher> updateFetchers,
                             BotClient botClient,
                             RepositoryFacade repositoryFacade) {
        this.linkCheckerWrapper = linkCheckerWrapper;
        this.updateFetchers = updateFetchers;
        this.botClient = botClient;
        this.repositoryFacade = repositoryFacade;
    }

    public void processLink(Link link, List<Subscription> subscriptions) {
        if (subscriptions.isEmpty()) {
            log.debug("No subscribers for link: {}", link.getUrl());
            return;
        }

        Timestamp lastUpdated = linkCheckerWrapper.fetchLastUpdated(link.getUrl());
        if (lastUpdated != null && lastUpdated.after(link.getLastUpdated())) {
            List<UpdateEvent> events = fetchDetailedUpdates(link.getUrl(), link.getLastUpdated());
            if (!events.isEmpty()) {
                notifySubscribers(link, subscriptions, events);
                link.setLastUpdated(lastUpdated);
                repositoryFacade.save(link);
            } else {
                log.info("Date changed but no detailed events for {}", link.getUrl());
                link.setLastUpdated(lastUpdated);
                repositoryFacade.save(link);
            }
        }
    }

    private List<UpdateEvent> fetchDetailedUpdates(String url, Timestamp since) {
        for (LinkUpdateFetcher fetcher : updateFetchers) {
            if (fetcher.supports(url)) {
                try {
                    return fetcher.fetchUpdates(url, since);
                } catch (Exception e) {
                    log.error("Error fetching detailed updates for {}", url, e);
                    return List.of();
                }
            }
        }
        log.debug("No LinkUpdateFetcher supports URL: {}", url);
        return List.of();
    }

    private void notifySubscribers(Link link, List<Subscription> subscriptions, List<UpdateEvent> events) {
        List<Long> chatIds = subscriptions.stream()
            .map(Subscription::getChatId)
            .collect(Collectors.toList());

        for (UpdateEvent event : events) {
            String message = formatUpdateMessage(event);
            LinkUpdateRequest update = new LinkUpdateRequest(link.getId(), link.getUrl(), message, chatIds);
            botClient.sendUpdate(update);
            log.info("Sent update for link {} to {} chats: {}", link.getUrl(), chatIds.size(), event.type());
        }
    }

    private String formatUpdateMessage(UpdateEvent event) {
        return String.format(
            "Новое обновление!%nТип: %s%nНазвание: %s%nАвтор: %s%nВремя: %s%nПревью: %s",
            event.type(), event.title(), event.author(), event.createdAt(), event.preview());
    }
}
