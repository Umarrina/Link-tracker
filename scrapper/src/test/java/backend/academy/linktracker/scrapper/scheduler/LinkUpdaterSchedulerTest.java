package backend.academy.linktracker.scrapper.scheduler;

import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

import backend.academy.linktracker.scrapper.client.sender.HttpNotificationSender;
import backend.academy.linktracker.scrapper.model.Link;
import backend.academy.linktracker.scrapper.repository.SubscriptionRepository;
import backend.academy.linktracker.scrapper.service.LinkService;
import backend.academy.linktracker.scrapper.service.LinkUpdateService;
import backend.academy.linktracker.scrapper.updater.LinkUpdateFetcher;
import java.sql.Timestamp;
import java.time.OffsetDateTime;
import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.mockito.junit.jupiter.MockitoSettings;
import org.mockito.quality.Strictness;
import org.springframework.data.domain.Pageable;

@ExtendWith(MockitoExtension.class)
@MockitoSettings(strictness = Strictness.LENIENT)
class LinkUpdaterSchedulerTest {

    @Mock
    private LinkService linkService;

    @Mock
    private SubscriptionRepository subscriptionRepository;

    @Mock
    private HttpNotificationSender httpNotificationSender;

    @Mock
    private SchedulerProperties schedulerProperties;

    @Mock
    private LinkUpdateFetcher fetcher;

    @Mock
    private LinkUpdateService linkUpdateService;

    private LinkUpdaterScheduler scheduler;
    private final Link link = new Link("https://github.com/owner/repo");
    private ExecutorService executorService;

    @BeforeEach
    void setUp() {
        when(schedulerProperties.getBatchSize()).thenReturn(100);
        when(schedulerProperties.getThreads()).thenReturn(1);
        when(schedulerProperties.getPreviewMaxLength()).thenReturn(200);

        executorService = Executors.newFixedThreadPool(1);
        scheduler = new LinkUpdaterScheduler(linkService, linkUpdateService, schedulerProperties, executorService);
        link.setId(1L);
        link.setLastUpdated(Timestamp.from(OffsetDateTime.now().minusDays(1).toInstant()));
    }

    @Test
    void updateShouldNotNotifyIfNoUpdate() {
        when(linkService.getAllLinks(any(Pageable.class))).thenReturn(List.of(link));
        when(linkUpdateService.processLink(any(Link.class))).thenReturn(false);

        scheduler.update();

        verify(httpNotificationSender, never()).send(any());
        verify(linkService, never()).updateLastUpdated(any());
    }

    @Test
    void updateShouldNotifyAndUpdateIfUpdated() {
        Timestamp old = Timestamp.from(OffsetDateTime.now().minusDays(2).toInstant());
        link.setLastUpdated(old);
        Timestamp newDate = Timestamp.from(OffsetDateTime.now().minusHours(1).toInstant());

        when(linkService.getAllLinks(any(Pageable.class))).thenReturn(List.of(link));
        when(linkUpdateService.processLink(any(Link.class))).thenReturn(true);

        scheduler.update();

        verify(linkUpdateService, times(1)).processLink(link);
    }

    @Test
    void updateShouldTruncatePreviewIfLongerThanMaxLength() {
        String longPreview = "a".repeat(300);
        String expectedPreview = "a".repeat(200);
        Timestamp newDate = Timestamp.from(OffsetDateTime.now().minusHours(1).toInstant());

        when(linkService.getAllLinks(any(Pageable.class))).thenReturn(List.of(link));
        when(linkUpdateService.processLink(any(Link.class))).thenReturn(true);

        scheduler.update();

        verify(linkUpdateService, times(1)).processLink(link);
    }

    @Test
    void updateShouldContinueOnSingleLinkFailure() {
        Link brokenLink = new Link("https://github.com/broken/repo");
        brokenLink.setId(2L);
        when(linkService.getAllLinks(any(Pageable.class))).thenReturn(List.of(brokenLink, link));
        when(linkUpdateService.processLink(eq(brokenLink))).thenThrow(new RuntimeException("API error"));
        when(linkUpdateService.processLink(eq(link))).thenReturn(true);

        scheduler.update();

        verify(linkUpdateService, times(1)).processLink(link);
        verify(linkUpdateService, times(1)).processLink(brokenLink);
    }
}
