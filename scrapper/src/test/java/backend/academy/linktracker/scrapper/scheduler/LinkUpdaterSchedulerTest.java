package backend.academy.linktracker.scrapper.scheduler;

import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

import backend.academy.linktracker.scrapper.SchedulerProperties;
import backend.academy.linktracker.scrapper.client.BotClient;
import backend.academy.linktracker.scrapper.client.LinkCheckerWrapper;
import backend.academy.linktracker.scrapper.dto.request.LinkUpdateRequest;
import backend.academy.linktracker.scrapper.model.Link;
import backend.academy.linktracker.scrapper.model.Subscription;
import backend.academy.linktracker.scrapper.model.UpdateEvent;
import backend.academy.linktracker.scrapper.repository.RepositoryFacade;
import backend.academy.linktracker.scrapper.service.LinkService;
import backend.academy.linktracker.scrapper.updater.LinkUpdateFetcher;
import java.sql.Timestamp;
import java.time.OffsetDateTime;
import java.util.List;
import java.util.Map;
import java.util.Set;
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
    private RepositoryFacade repositoryFacade;

    @Mock
    private BotClient botClient;

    @Mock
    private LinkCheckerWrapper linkCheckerWrapper;

    @Mock
    private SchedulerProperties schedulerProperties;

    private LinkUpdaterScheduler scheduler;
    private final String url = "https://github.com/owner/repo";
    private final Link link = new Link(url);

    @BeforeEach
    void setUp() {
        when(schedulerProperties.getBatchSize()).thenReturn(100);
        when(schedulerProperties.getThreads()).thenReturn(1);
        scheduler = new LinkUpdaterScheduler(
                linkService, repositoryFacade, botClient, linkCheckerWrapper, List.of(), schedulerProperties);
    }

    @Test
    void update_shouldCallGetAllLinks() {
        when(linkService.getAllLinks(any(Pageable.class))).thenReturn(List.of());
        scheduler.update();
        verify(linkService, atLeastOnce()).getAllLinks(any(Pageable.class));
    }

    @Test
    void update_shouldNotNotifyIfNoUpdate() {
        link.setLastUpdated(Timestamp.from(OffsetDateTime.now().minusDays(1).toInstant()));
        when(linkService.getAllLinks(any(Pageable.class))).thenReturn(List.of(link));
        when(linkCheckerWrapper.fetchLastUpdated(url)).thenReturn(link.getLastUpdated());

        scheduler.update();

        verify(botClient, never()).sendUpdate(any());
    }

    @Test
    void update_shouldNotifyAndUpdateIfUpdated() {
        Timestamp oldDate = Timestamp.from(OffsetDateTime.now().minusDays(2).toInstant());
        link.setLastUpdated(oldDate);
        Timestamp newDate = Timestamp.from(OffsetDateTime.now().minusHours(1).toInstant());

        when(linkService.getAllLinks(any(Pageable.class))).thenReturn(List.of(link));
        when(linkCheckerWrapper.fetchLastUpdated(url)).thenReturn(newDate);

        List<Subscription> subs = List.of(new Subscription(1L, link, Set.of()));
        when(repositoryFacade.findSubscriptionsByLinkIds(List.of(link.getId()))).thenReturn(Map.of(link.getId(), subs));

        LinkUpdateFetcher fakeFetcher = mock(LinkUpdateFetcher.class);
        when(fakeFetcher.supports(url)).thenReturn(true);
        UpdateEvent event = new UpdateEvent("title", "author", newDate, "preview", "issue");
        when(fakeFetcher.fetchUpdates(eq(url), any(Timestamp.class))).thenReturn(List.of(event));

        scheduler = new LinkUpdaterScheduler(
                linkService,
                repositoryFacade,
                botClient,
                linkCheckerWrapper,
                List.of(fakeFetcher),
                schedulerProperties);

        scheduler.update();

        verify(botClient).sendUpdate(any(LinkUpdateRequest.class));
        verify(linkService).updateLastUpdated(link);
    }

    @Test
    void update_shouldSkipIfCheckerFails() {
        when(linkService.getAllLinks(any(Pageable.class))).thenReturn(List.of(link));
        when(linkCheckerWrapper.fetchLastUpdated(url)).thenThrow(new RuntimeException("API error"));

        scheduler.update();

        verify(botClient, never()).sendUpdate(any());
    }

    @Test
    void update_shouldSkipIfNoCheckerSupports() {
        when(linkService.getAllLinks(any(Pageable.class))).thenReturn(List.of(link));
        when(linkCheckerWrapper.fetchLastUpdated(url)).thenReturn(null);

        scheduler.update();

        verify(botClient, never()).sendUpdate(any());
        verify(linkService, never()).updateLastUpdated(any());
    }
}
