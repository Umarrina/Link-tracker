package backend.academy.linktracker.scrapper.scheduler;

import backend.academy.linktracker.scrapper.SchedulerProperties;
import backend.academy.linktracker.scrapper.client.BotClient;
import backend.academy.linktracker.scrapper.client.LinkCheckerWrapper;
import backend.academy.linktracker.scrapper.client.LinkUpdateFetcher;
import backend.academy.linktracker.scrapper.dto.request.LinkUpdateRequest;
import backend.academy.linktracker.scrapper.model.Link;
import backend.academy.linktracker.scrapper.model.Subscription;
import backend.academy.linktracker.scrapper.model.UpdateEvent;
import backend.academy.linktracker.scrapper.repository.RepositoryFacade;
import backend.academy.linktracker.scrapper.service.LinkService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.stream.Collectors;

@Component
public class LinkUpdaterScheduler {
    private static final Logger log = LoggerFactory.getLogger(LinkUpdaterScheduler.class);

    private final LinkService linkService;
    private final RepositoryFacade repositoryFacade;
    private final BotClient botClient;
    private final LinkCheckerWrapper linkCheckerWrapper;
    private final List<LinkUpdateFetcher> updateFetchers;
    private final SchedulerProperties schedulerProperties;

    public LinkUpdaterScheduler(
        LinkService linkService,
        RepositoryFacade repositoryFacade,
        BotClient botClient,
        LinkCheckerWrapper linkCheckerWrapper,
        List<LinkUpdateFetcher> updateFetchers,
        SchedulerProperties schedulerProperties) {
        this.linkService = linkService;
        this.repositoryFacade = repositoryFacade;
        this.botClient = botClient;
        this.linkCheckerWrapper = linkCheckerWrapper;
        this.updateFetchers = updateFetchers;
        this.schedulerProperties = schedulerProperties;
    }

    @Scheduled(fixedDelayString = "${app.scheduler.interval}")
    public void update() {
        int pageSize = schedulerProperties.getBatchSize();
        int threads = schedulerProperties.getThreads();
        int pageNumber = 0;
        boolean hasNext = true;

        log.info("Starting link update check, batchSize={}, threads={}", pageSize, threads);

        while (hasNext) {
            Pageable pageable = PageRequest.of(pageNumber, pageSize, Sort.by("id").ascending());
            Collection<Link> linksPage = linkService.getAllLinks(pageable);
            if (linksPage.isEmpty()) {
                break;
            }

            List<Long> linkIds = linksPage.stream().map(Link::getId).collect(Collectors.toList());
            Map<Long, List<Subscription>> subscriptionsMap =
                repositoryFacade.findSubscriptionsByLinkIds(linkIds);

            ExecutorService executor = Executors.newFixedThreadPool(threads);
            List<Future<?>> futures = new ArrayList<>();
            List<String> failedUrls = new ArrayList<>();

            for (Link link : linksPage) {
                futures.add(executor.submit(() -> {
                    try {
                        processLink(link, subscriptionsMap.getOrDefault(link.getId(), List.of()));
                    } catch (Exception e) {
                        log.error("Failed to process link: {}", link.getUrl(), e);
                        synchronized (failedUrls) {
                            failedUrls.add(link.getUrl());
                        }
                    }
                }));
            }

            for (Future<?> future : futures) {
                try {
                    future.get();
                } catch (Exception e) {
                    log.error("Unexpected error during parallel processing", e);
                }
            }
            executor.shutdown();

            if (!failedUrls.isEmpty()) {
                log.warn("Failed to process {} links: {}", failedUrls.size(), failedUrls);
            }

            pageNumber++;
            hasNext = linksPage.size() == pageSize;
        }
    }

    private void processLink(Link link, List<Subscription> subscriptions) {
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
                linkService.updateLastUpdated(link);
            } else {
                log.info("Date changed but no detailed events for {}", link.getUrl());
                link.setLastUpdated(lastUpdated);
                linkService.updateLastUpdated(link);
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
            LinkUpdateRequest update = new LinkUpdateRequest(
                link.getId(),
                link.getUrl(),
                message,
                chatIds
            );
            botClient.sendUpdate(update);
            log.info("Sent update for link {} to {} chats: {}", link.getUrl(), chatIds.size(), event.type());
        }
    }

    private String formatUpdateMessage(UpdateEvent event) {
        return String.format("""
                Новое обновление!
                Тип: %s
                Название: %s
                Автор: %s
                Время: %s
                Превью: %s""",
            event.type(),
            event.title(),
            event.author(),
            event.createdAt(),
            event.preview()
        );
    }
}
