package backend.academy.linktracker.scrapper.scheduler;

import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

import backend.academy.linktracker.scrapper.model.Link;
import backend.academy.linktracker.scrapper.model.Subscription;
import backend.academy.linktracker.scrapper.repository.RepositoryFacade;
import backend.academy.linktracker.scrapper.service.LinkService;
import backend.academy.linktracker.scrapper.service.LinkUpdateService;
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
    private LinkUpdateService linkUpdateService;

    @Mock
    private SchedulerProperties schedulerProperties;

    private LinkUpdaterScheduler scheduler;
    private final String url = "https://github.com/owner/repo";
    private final Link link = new Link(url);

    @BeforeEach
    void setUp() {
        when(schedulerProperties.getBatchSize()).thenReturn(1);   // <-- важно!
        when(schedulerProperties.getThreads()).thenReturn(1);
        link.setId(1L);
        scheduler = new LinkUpdaterScheduler(linkService, repositoryFacade, linkUpdateService, schedulerProperties);
    }

    @Test
    void update_shouldCallGetAllLinks() {
        when(linkService.getAllLinks(any(Pageable.class))).thenReturn(List.of());
        scheduler.update();
        verify(linkService, atLeastOnce()).getAllLinks(any(Pageable.class));
    }

    @Test
    void update_shouldProcessLinksWhenExist() {
        Timestamp oldDate = Timestamp.from(OffsetDateTime.now().minusDays(1).toInstant());
        link.setLastUpdated(oldDate);
        when(linkService.getAllLinks(any(Pageable.class))).thenReturn(List.of(link));
        List<Subscription> subs = List.of(new Subscription(1L, link, Set.of()));
        when(repositoryFacade.findSubscriptionsByLinkIds(List.of(link.getId())))
            .thenReturn(Map.of(link.getId(), subs));

        scheduler.update();

        verify(linkUpdateService).processLink(eq(link), eq(subs));
    }

    @Test
    void update_shouldHandleEmptySubscriptions() {
        when(linkService.getAllLinks(any(Pageable.class))).thenReturn(List.of(link));
        when(repositoryFacade.findSubscriptionsByLinkIds(List.of(link.getId())))
            .thenReturn(Map.of());

        scheduler.update();

        verify(linkUpdateService).processLink(eq(link), eq(List.of()));
    }

    @Test
    void update_shouldContinueOnProcessLinkException() {
        when(linkService.getAllLinks(any(Pageable.class))).thenReturn(List.of(link));
        when(repositoryFacade.findSubscriptionsByLinkIds(List.of(link.getId())))
            .thenReturn(Map.of());
        doThrow(new RuntimeException("Test exception")).when(linkUpdateService).processLink(any(), any());

        scheduler.update();

        verify(linkUpdateService).processLink(any(), any());
    }

    @Test
    void update_shouldProcessMultiplePages() {
        Link link2 = new Link("https://github.com/owner/repo2");
        link2.setId(2L);
        when(linkService.getAllLinks(any(Pageable.class)))
            .thenReturn(List.of(link))       // page 0
            .thenReturn(List.of(link2))      // page 1
            .thenReturn(List.of());          // page 2
        when(repositoryFacade.findSubscriptionsByLinkIds(anyList()))
            .thenReturn(Map.of());

        scheduler.update();

        verify(linkUpdateService, times(2)).processLink(any(), any());
    }
}
