package backend.academy.linktracker.scrapper.scheduler;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

import backend.academy.linktracker.scrapper.client.BotClient;
import backend.academy.linktracker.scrapper.client.LinkCheckerWrapper;
import backend.academy.linktracker.scrapper.dto.request.LinkUpdateRequest;
import backend.academy.linktracker.scrapper.model.Link;
import backend.academy.linktracker.scrapper.model.Subscription;
import backend.academy.linktracker.scrapper.repository.inMemory.SubscriptionRepositoryInMemory;
import backend.academy.linktracker.scrapper.service.LinkService;
import java.time.OffsetDateTime;
import java.util.List;
import java.util.Set;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class LinkUpdaterSchedulerTest {

    @Mock
    private LinkService linkService;

    @Mock
    private SubscriptionRepositoryInMemory subscriptionRepositoryInMemory;

    @Mock
    private BotClient botClient;

    @Mock
    private LinkCheckerWrapper linkCheckerWrapper;

    private LinkUpdaterScheduler scheduler;

    private final String url = "https://github.com/owner/repo";
    private final Link link = new Link(url);

    @BeforeEach
    void setUp() {
        // ARRANGE (scheduler creation)
        scheduler =
                new LinkUpdaterScheduler(linkService, subscriptionRepositoryInMemory, botClient, linkCheckerWrapper);
    }

    @Test
    void update_shouldNotNotifyIfNoUpdate() {
        // ARRANGE
        link.setLastUpdated(OffsetDateTime.now().minusDays(1));
        when(linkService.getAllLinks()).thenReturn(List.of(link));
        when(linkCheckerWrapper.isSupported(url)).thenReturn(true);
        when(linkCheckerWrapper.fetchLastUpdated(url)).thenReturn(link.getLastUpdated());

        // ACT
        scheduler.update();

        // ASSERT
        verify(botClient, never()).sendUpdate(any());
    }

    @Test
    void update_shouldNotifyAndUpdateIfUpdated() {
        // ARRANGE
        OffsetDateTime oldDate = OffsetDateTime.now().minusDays(2);
        link.setLastUpdated(oldDate);
        OffsetDateTime newDate = OffsetDateTime.now().minusHours(1);
        when(linkService.getAllLinks()).thenReturn(List.of(link));
        when(linkCheckerWrapper.isSupported(url)).thenReturn(true);
        when(linkCheckerWrapper.fetchLastUpdated(url)).thenReturn(newDate);
        List<Subscription> subs = List.of(new Subscription(1L, link, Set.of()), new Subscription(2L, link, Set.of()));
        when(subscriptionRepositoryInMemory.findByLink(link)).thenReturn(subs);

        // ACT
        scheduler.update();

        // ASSERT
        verify(botClient).sendUpdate(any(LinkUpdateRequest.class));
        assertThat(link.getLastUpdated()).isEqualTo(newDate);
    }

    @Test
    void update_shouldSkipIfCheckerFails() {
        // ARRANGE
        when(linkService.getAllLinks()).thenReturn(List.of(link));
        when(linkCheckerWrapper.isSupported(url)).thenReturn(true);
        when(linkCheckerWrapper.fetchLastUpdated(url)).thenThrow(new RuntimeException("API error"));

        // ACT
        scheduler.update();

        // ASSERT
        verify(botClient, never()).sendUpdate(any());
    }

    @Test
    void update_shouldSkipIfNoCheckerSupports() {
        // ARRANGE
        when(linkService.getAllLinks()).thenReturn(List.of(link));
        when(linkCheckerWrapper.isSupported(url)).thenReturn(false);

        // ACT
        scheduler.update();

        // ASSERT
        verify(linkCheckerWrapper, never()).fetchLastUpdated(anyString());
        verify(botClient, never()).sendUpdate(any());
    }
}
