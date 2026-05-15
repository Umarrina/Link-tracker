package backend.academy.linktracker.scrapper.scheduler;

import backend.academy.linktracker.scrapper.model.Link;
import backend.academy.linktracker.scrapper.service.LinkService;
import backend.academy.linktracker.scrapper.service.LinkUpdateService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Future;
import java.util.concurrent.TimeUnit;

@Component
public class LinkUpdaterScheduler {
    private static final Logger log = LoggerFactory.getLogger(LinkUpdaterScheduler.class);
    private final LinkService linkService;
    private final LinkUpdateService linkUpdateService;
    private final SchedulerProperties schedulerProperties;
    private final ExecutorService executorService;

    public LinkUpdaterScheduler(LinkService linkService,
                                LinkUpdateService linkUpdateService,
                                SchedulerProperties schedulerProperties,
                                ExecutorService executorService) {
        this.linkService = linkService;
        this.linkUpdateService = linkUpdateService;
        this.schedulerProperties = schedulerProperties;
        this.executorService = executorService;
    }

    @Scheduled(fixedDelayString = "${app.scheduler.interval}")
    public void update() {
        int pageSize = schedulerProperties.getBatchSize();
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
            processBatch(linkList);

            pageNumber++;
            hasNext = links.size() == pageSize;
        }
        log.info("Finished batch link update check");
    }

    private void processBatch(List<Link> links) {
        int threads = schedulerProperties.getThreads();
        int chunkSize = (links.size() + threads - 1) / threads;
        List<Future<?>> futures = new ArrayList<>();

        for (int i = 0; i < threads; i++) {
            int start = i * chunkSize;
            int end = Math.min(start + chunkSize, links.size());
            if (start >= links.size()) break;
            List<Link> sublist = links.subList(start, end);
            futures.add(executorService.submit(() -> {
                for (Link link : sublist) {
                    try {
                        linkUpdateService.processLink(link);
                    } catch (Exception e) {
                        log.error("Failed to process link: {}", link.getUrl(), e);
                    }
                }
            }));
        }

        for (Future<?> future : futures) {
            try {
                future.get(5, TimeUnit.MINUTES);
            } catch (Exception e) {
                log.error("Error in batch processing", e);
            }
        }
    }
}
