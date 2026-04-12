package backend.academy.linktracker.scrapper.scheduler;

import backend.academy.linktracker.scrapper.SchedulerProperties;
import backend.academy.linktracker.scrapper.client.BotClient;
import backend.academy.linktracker.scrapper.client.LinkUpdateFetcher;
import backend.academy.linktracker.scrapper.dto.request.LinkUpdateRequest;
import backend.academy.linktracker.scrapper.model.Link;
import backend.academy.linktracker.scrapper.model.Subscription;
import backend.academy.linktracker.scrapper.model.UpdateEvent;
import backend.academy.linktracker.scrapper.repository.SubscriptionRepository;
import backend.academy.linktracker.scrapper.service.LinkService;
import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.TimeUnit;
import java.util.stream.Collectors;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

@Component
public class LinkUpdaterScheduler {
    private static final Logger log = LoggerFactory.getLogger(LinkUpdaterScheduler.class);
    private final LinkService linkService;
    private final SubscriptionRepository subscriptionRepository;
    private final BotClient botClient;
    private final List<LinkUpdateFetcher> fetchers;
    private final SchedulerProperties schedulerProperties;

    public LinkUpdaterScheduler(
            LinkService linkService,
            SubscriptionRepository subscriptionRepository,
            BotClient botClient,
            List<LinkUpdateFetcher> fetchers,
            SchedulerProperties schedulerProperties ) {
        this.linkService = linkService;
        this.subscriptionRepository = subscriptionRepository;
        this.botClient = botClient;
        this.fetchers = fetchers;
        this.schedulerProperties = schedulerProperties;
    }

    @Scheduled(fixedDelayString = "${app.scheduler.interval}")
    public void update() {
        int pageSize = 100;
        int pageNumber = 0;
        boolean hasNext = true;
        log.info("Starting link update check");

        while (hasNext) {
            Pageable pageable = PageRequest.of(pageNumber, pageSize);
            Collection<Link> links = linkService.getAllLinks(pageable);
            if (links.isEmpty()) {
                break;
            }
            List<Link> linkList = new ArrayList<>(links);
            int threads = schedulerProperties.getThreads();
            ExecutorService executor = Executors.newFixedThreadPool(threads);
            List<Future<?>> futures = new ArrayList<>();

            int chunkSize = (linkList.size() + threads - 1) / threads;
            for (int i = 0; i < threads; i++) {
                int start = i * chunkSize;
                int end = Math.min(start + chunkSize, linkList.size());
                if (start >= linkList.size()) break;
                List<Link> sublist = linkList.subList(start, end);
                futures.add(executor.submit(() -> processBatch(sublist)));
            }
            executor.shutdown();
            for (Future<?> future : futures) {
                try {
                    future.get(5, TimeUnit.MINUTES);
                } catch (Exception e) {
                    log.error("Error in batch processing", e);
                }
            }

            pageNumber++;
            hasNext = links.size() == pageSize;
        }
        log.info("Finished batch link update check");
    }

    private void processBatch(List<Link> links) {
        for (Link link : links) {
            try {
                processLink(link);
            } catch (Exception e) {
                log.error("Failed to process link: {}", link.getUrl(), e);
            }
        }
    }

    private void processLink(Link link) {
        LinkUpdateFetcher fetcher = fetchers.stream()
            .filter(f -> f.supports(link.getUrl()))
            .findFirst()
            .orElse(null);
        if (fetcher == null) {
            log.debug("No fetcher for link: {}", link.getUrl());
            return;
        }

        Timestamp lastChecked = link.getLastUpdated();
        List<UpdateEvent> events = fetcher.fetchUpdates(link.getUrl(), lastChecked);
        if (events.isEmpty()) {
            return;
        }

        Timestamp maxDate = events.stream()
            .map(UpdateEvent::getCreatedAt)
            .max(Timestamp::compareTo)
            .orElse(lastChecked);
        link.setLastUpdated(maxDate);
        linkService.updateLastUpdated(link); // через сервис

        List<Long> chatIds = subscriptionRepository.findByLink(link).stream()
            .map(Subscription::getChatId)
            .collect(Collectors.toList());
        if (chatIds.isEmpty()) {
            return;
        }

        for (UpdateEvent event : events) {
            String description = formatDescription(event);
            LinkUpdateRequest update = new LinkUpdateRequest(
                link.getId(),
                link.getUrl(),
                description,
                chatIds
            );
            try {
                botClient.sendUpdate(update);
            } catch (Exception e) {
                log.error("Failed to send update for link {} event {}", link.getUrl(), event.getTitle(), e);
            }
        }
    }

    private String formatDescription(UpdateEvent event) {
        return String.format(
            "[%s] %s\nАвтор: %s\nВремя: %s\nПревью: %s",
            event.getType().toUpperCase(),
            event.getTitle(),
            event.getAuthor(),
            event.getCreatedAt(),
            event.getPreview()
        );
    }
}
