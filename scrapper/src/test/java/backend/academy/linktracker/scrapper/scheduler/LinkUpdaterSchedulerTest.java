package backend.academy.linktracker.scrapper.scheduler;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

import backend.academy.linktracker.scrapper.client.BotClient;
import backend.academy.linktracker.scrapper.client.LinkChecker;
import backend.academy.linktracker.scrapper.client.LinkCheckerWrapper;
import backend.academy.linktracker.scrapper.dto.request.LinkUpdateRequest;
import backend.academy.linktracker.scrapper.model.Link;
import backend.academy.linktracker.scrapper.model.Subscription;
import backend.academy.linktracker.scrapper.repository.RepositoryFacade;
import backend.academy.linktracker.scrapper.service.LinkService;
import java.sql.Timestamp;
import java.time.OffsetDateTime;
import java.util.Collections;
import java.util.List;
import java.util.Set;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Pageable;

@ExtendWith(MockitoExtension.class)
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
    private LinkChecker linkChecker;

    private LinkUpdaterScheduler scheduler;

    private final String url = "https://github.com/owner/repo";
    private final Link link = new Link(url);

    @BeforeEach
    void setUp() {
        scheduler = new LinkUpdaterScheduler(linkService, repositoryFacade, botClient, linkCheckerWrapper);
    }

    @Test
    void update_shouldCallGetAllLinks() {
        when(linkService.getAllLinks(any(Pageable.class))).thenReturn(Collections.emptyList());

        scheduler.update();

        verify(linkService, atLeastOnce()).getAllLinks(any(Pageable.class));
    }

    @Test
    void update_shouldNotNotifyIfNoUpdate() {
        link.setLastUpdated(Timestamp.from(OffsetDateTime.now().minusDays(1).toInstant()));
        when(linkService.getAllLinks(any(Pageable.class))).thenReturn(List.of(link));
        when(linkCheckerWrapper.getAll()).thenReturn(List.of(linkChecker));
        when(linkChecker.supports(url)).thenReturn(true);
        when(linkChecker.fetchLastUpdated(url)).thenReturn(link.getLastUpdated());

        scheduler.update();

        verify(botClient, never()).sendUpdate(any());
    }

    @Test
    void update_shouldNotifyAndUpdateIfUpdated() {
        Timestamp oldDate = Timestamp.from(OffsetDateTime.now().minusDays(2).toInstant());
        link.setLastUpdated(oldDate);
        Timestamp newDate = Timestamp.from(OffsetDateTime.now().minusHours(1).toInstant());

        when(linkService.getAllLinks(any(Pageable.class))).thenReturn(List.of(link));
        when(linkCheckerWrapper.getAll()).thenReturn(List.of(linkChecker));
        when(linkChecker.supports(url)).thenReturn(true);
        when(linkChecker.fetchLastUpdated(url)).thenReturn(newDate);

        List<Subscription> subs = List.of(
            new Subscription(1L, link, Set.of()),
            new Subscription(2L, link, Set.of())
        );
        when(repositoryFacade.findByLink(link)).thenReturn(subs);

        scheduler.update();

        verify(botClient).sendUpdate(any(LinkUpdateRequest.class));
        assertThat(link.getLastUpdated()).isEqualTo(newDate);
    }

    @Test
    void update_shouldSkipIfCheckerFails() {
        when(linkService.getAllLinks(any(Pageable.class))).thenReturn(List.of(link));
        when(linkCheckerWrapper.getAll()).thenReturn(List.of(linkChecker));
        when(linkChecker.supports(url)).thenReturn(true);
        when(linkChecker.fetchLastUpdated(url)).thenThrow(new RuntimeException("API error"));

        scheduler.update();

        verify(botClient, never()).sendUpdate(any());
    }

    @Test
    void update_shouldSkipIfNoCheckerSupports() {
        when(linkService.getAllLinks(any(Pageable.class))).thenReturn(List.of(link));
        when(linkCheckerWrapper.getAll()).thenReturn(List.of(linkChecker));
        when(linkChecker.supports(url)).thenReturn(false); // ни один проверяльщик не поддерживает

        scheduler.update();

        verify(botClient, never()).sendUpdate(any());
        verify(linkService, never()).updateLink(any());
    }
}
