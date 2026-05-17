package backend.academy.linktracker.scrapper.service;

import backend.academy.linktracker.scrapper.client.sender.HttpNotificationSender;
import backend.academy.linktracker.scrapper.client.sender.NotificationSender;
import backend.academy.linktracker.scrapper.dto.request.LinkUpdateRequest;
import backend.academy.linktracker.scrapper.model.Link;
import backend.academy.linktracker.scrapper.model.Subscription;
import backend.academy.linktracker.scrapper.model.UpdateEvent;
import backend.academy.linktracker.scrapper.repository.SubscriptionRepository;
import backend.academy.linktracker.scrapper.scheduler.SchedulerProperties;
import backend.academy.linktracker.scrapper.updater.LinkUpdateFetcher;
import java.sql.Timestamp;
import java.util.List;
import java.util.stream.Collectors;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

@Service
public class LinkUpdateService {
    private static final Logger log = LoggerFactory.getLogger(LinkUpdateService.class);
    private final LinkService linkService;
    private final SubscriptionRepository subscriptionRepository;
    private final NotificationSender sender;
    private final List<LinkUpdateFetcher> fetchers;
    private final SchedulerProperties schedulerProperties;

    public LinkUpdateService(
            LinkService linkService,
            SubscriptionRepository subscriptionRepository,
            NotificationSender sender,
            List<LinkUpdateFetcher> fetchers,
            SchedulerProperties schedulerProperties) {
        this.linkService = linkService;
        this.subscriptionRepository = subscriptionRepository;
        this.sender = sender;
        this.fetchers = fetchers;
        this.schedulerProperties = schedulerProperties;
    }

    public boolean processLink(Link link) {
        LinkUpdateFetcher fetcher = fetchers.stream()
                .filter(f -> f.supports(link.getUrl()))
                .findFirst()
                .orElse(null);
        if (fetcher == null) {
            log.debug("No fetcher for link: {}", link.getUrl());
            return false;
        }

        Timestamp lastChecked = link.getLastUpdated();
        List<UpdateEvent> events = fetcher.fetchUpdates(link.getUrl(), lastChecked);
        if (events.isEmpty()) {
            return false;
        }

        Timestamp maxDate = events.stream()
                .map(UpdateEvent::createdAt)
                .max(Timestamp::compareTo)
                .orElse(lastChecked);
        link.setLastUpdated(maxDate);
        linkService.updateLastUpdated(link);

        List<Long> chatIds = subscriptionRepository.findByLink(link).stream()
                .map(Subscription::getChatId)
                .collect(Collectors.toList());
        if (chatIds.isEmpty()) {
            return false;
        }

        for (UpdateEvent event : events) {
            String description = formatDescription(event);
            LinkUpdateRequest update = new LinkUpdateRequest(link.getId(), link.getUrl(), description, chatIds);
            try {
                sender.send(update);
            } catch (Exception e) {
                log.error("Failed to send update for link {} event {}", link.getUrl(), event.title(), e);
            }
        }
        return true;
    }

    private String formatDescription(UpdateEvent event) {
        String preview = event.preview();
        int maxLen = schedulerProperties.getPreviewMaxLength();
        if (preview != null && preview.length() > maxLen) {
            preview = preview.substring(0, maxLen);
        }
        return String.format(
                "[%s] %s%nАвтор: %s%nВремя: %s%nПревью: %s",
                event.type().toUpperCase(), event.title(), event.author(), event.createdAt(), preview);
    }
}
