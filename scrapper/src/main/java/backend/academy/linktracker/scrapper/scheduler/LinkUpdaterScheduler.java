package backend.academy.linktracker.scrapper.scheduler;

import backend.academy.linktracker.scrapper.model.Link;
import backend.academy.linktracker.scrapper.model.Subscription;
import backend.academy.linktracker.scrapper.repository.RepositoryFacade;
import backend.academy.linktracker.scrapper.service.LinkService;
import backend.academy.linktracker.scrapper.service.LinkUpdateService;
import jakarta.annotation.PreDestroy;
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.TimeUnit;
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
    private final LinkUpdateService linkUpdateService;
    private final SchedulerProperties schedulerProperties;
    private final ExecutorService executor;

    public LinkUpdaterScheduler(LinkService linkService,
                                RepositoryFacade repositoryFacade,
                                LinkUpdateService linkUpdateService,
                                SchedulerProperties schedulerProperties) {
        this.linkService = linkService;
        this.repositoryFacade = repositoryFacade;
        this.linkUpdateService = linkUpdateService;
        this.schedulerProperties = schedulerProperties;
        this.executor = Executors.newFixedThreadPool(schedulerProperties.getThreads());
    }

    @PreDestroy
    public void shutdown() {
        executor.shutdown();
        try {
            if (!executor.awaitTermination(30, TimeUnit.SECONDS)) {
                executor.shutdownNow();
            }
        } catch (InterruptedException e) {
            executor.shutdownNow();
            Thread.currentThread().interrupt();
        }
    }

    @Scheduled(fixedDelayString = "${app.scheduler.interval}")
    public void update() {
        int batchSize = schedulerProperties.getBatchSize();
        int pageNumber = 0;
        boolean hasNext = true;

        log.info("Starting link update check, batchSize={}, threads={}", batchSize, schedulerProperties.getThreads());

        while (hasNext) {
            Pageable pageable = PageRequest.of(pageNumber, batchSize, Sort.by("id").ascending());
            Collection<Link> linksPage = linkService.getAllLinks(pageable);
            if (linksPage.isEmpty()) {
                break;
            }

            List<Long> linkIds = linksPage.stream().map(Link::getId).collect(Collectors.toList());
            Map<Long, List<Subscription>> subscriptionsMap = repositoryFacade.findSubscriptionsByLinkIds(linkIds);

            List<Future<?>> futures = new ArrayList<>();
            List<String> failedUrls = new ArrayList<>();

            for (Link link : linksPage) {
                final List<Subscription> subs = subscriptionsMap.getOrDefault(link.getId(), List.of());
                futures.add(executor.submit(() -> {
                    try {
                        linkUpdateService.processLink(link, subs);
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

            if (!failedUrls.isEmpty()) {
                log.warn("Failed to process {} links: {}", failedUrls.size(), failedUrls);
            }

            pageNumber++;
            hasNext = linksPage.size() == batchSize;
        }
    }
}
