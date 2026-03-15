//package backend.academy.linktracker.scrapper.scheduler;
//
//import static org.mockito.ArgumentMatchers.*;
//import static org.mockito.Mockito.*;
//
//import backend.academy.linktracker.scrapper.client.BotClient;
//import backend.academy.linktracker.scrapper.client.LinkChecker;
//import backend.academy.linktracker.scrapper.dto.request.LinkUpdateRequest;
//import backend.academy.linktracker.scrapper.model.Link;
//import backend.academy.linktracker.scrapper.model.Subscription;
//import backend.academy.linktracker.scrapper.repository.SubscriptionRepository;
//import backend.academy.linktracker.scrapper.service.LinkService;
//import java.time.OffsetDateTime;
//import java.util.List;
//import java.util.Set;
//import org.junit.jupiter.api.BeforeEach;
//import org.junit.jupiter.api.Test;
//import org.junit.jupiter.api.extension.ExtendWith;
//import org.mockito.InjectMocks;
//import org.mockito.Mock;
//import org.mockito.junit.jupiter.MockitoExtension;
//
//@ExtendWith(MockitoExtension.class)
//class LinkUpdaterSchedulerTest {
//
//    @Mock
//    private LinkService linkService;
//
//    @Mock
//    private SubscriptionRepository subscriptionRepository;
//
//    @Mock
//    private BotClient botClient;
//
//    @Mock
//    private LinkChecker linkChecker;
//
//    @InjectMocks
//    private LinkUpdaterScheduler scheduler;
//
//    private final String url = "https://github.com/owner/repo";
//    private final Link link = new Link(url);
//
//    @BeforeEach
//    void setUp() {
//        scheduler = new LinkUpdaterScheduler(linkService, subscriptionRepository, botClient, List.of(linkChecker));
//    }
//
//    @Test
//    void update_shouldNotNotifyIfNoUpdate() {
//        link.setLastUpdated(OffsetDateTime.now().minusDays(1));
//        when(linkService.getAllLinks()).thenReturn(List.of(link));
//        when(linkChecker.supports(url)).thenReturn(true);
//        when(linkChecker.fetchLastUpdated(url)).thenReturn(link.getLastUpdated()); // same date
//
//        scheduler.update();
//
//        verify(botClient, never()).sendUpdate(any());
//        verify(linkService, never()).updateLinkLastUpdated(any(), any());
//    }
//
//    @Test
//    void update_shouldNotifyAndUpdateIfUpdated() {
//        OffsetDateTime oldDate = OffsetDateTime.now().minusDays(2);
//        link.setLastUpdated(oldDate);
//        OffsetDateTime newDate = OffsetDateTime.now().minusHours(1);
//        when(linkService.getAllLinks()).thenReturn(List.of(link));
//        when(linkChecker.supports(url)).thenReturn(true);
//        when(linkChecker.fetchLastUpdated(url)).thenReturn(newDate);
//        List<Subscription> subs = List.of(
//            new Subscription(1L, link, Set.of()),
//            new Subscription(2L, link, Set.of())
//        );
//        when(subscriptionRepository.findByLink(link)).thenReturn(subs);
//
//        scheduler.update();
//
//        verify(botClient).sendUpdate(any(LinkUpdateRequest.class));
//        verify(linkService).updateLinkLastUpdated(link, newDate);
//    }
//
//    @Test
//    void update_shouldSkipIfCheckerFails() {
//        when(linkService.getAllLinks()).thenReturn(List.of(link));
//        when(linkChecker.supports(url)).thenReturn(true);
//        when(linkChecker.fetchLastUpdated(url)).thenThrow(new RuntimeException("API error"));
//
//        scheduler.update(); // should not propagate exception
//
//        verify(botClient, never()).sendUpdate(any());
//        verify(linkService, never()).updateLinkLastUpdated(any(), any());
//    }
//
//    @Test
//    void update_shouldSkipIfNoCheckerSupports() {
//        when(linkService.getAllLinks()).thenReturn(List.of(link));
//        when(linkChecker.supports(url)).thenReturn(false);
//
//        scheduler.update();
//
//        verify(linkChecker, never()).fetchLastUpdated(anyString());
//        verify(botClient, never()).sendUpdate(any());
//    }
//}
