package backend.academy.linktracker.scrapper.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

import backend.academy.linktracker.scrapper.client.LinkCheckerWrapper;
import backend.academy.linktracker.scrapper.exception.ChatNotFoundException;
import backend.academy.linktracker.scrapper.exception.LinkAlreadyExistsException;
import backend.academy.linktracker.scrapper.exception.UnsupportedLinkException;
import backend.academy.linktracker.scrapper.model.Chat;
import backend.academy.linktracker.scrapper.model.Link;
import backend.academy.linktracker.scrapper.model.Subscription;
import backend.academy.linktracker.scrapper.repository.RepositoryFacade;
import backend.academy.linktracker.scrapper.service.mapper.LinkMapper;
import backend.academy.linktracker.scrapper.service.model.LinkServiceData;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.Spy;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Pageable;

@ExtendWith(MockitoExtension.class)
class LinkServiceTest {

    @Mock
    private RepositoryFacade repositoryFacade;

    @Mock
    private LinkCheckerWrapper linkCheckerWrapper;

    @Mock
    private Pageable pageable;

    @Spy
    private LinkMapper linkMapper = new LinkMapper();

    private LinkService linkService;

    private final Long chatId = 1L;
    private final String url = "https://github.com/owner/repo";
    private final Set<String> tags = Set.of("work");

    @BeforeEach
    void setUp() {
        // ARRANGE
        linkService = new LinkService(repositoryFacade, linkCheckerWrapper, linkMapper);
    }

    @Test
    void getLinksShouldThrowChatNotFoundExceptionWhenChatNotFound() {
        // ARRANGE
        when(repositoryFacade.existsById(chatId)).thenReturn(false);

        // ACT & ASSERT
        assertThatThrownBy(() -> linkService.getLinks(chatId)).isInstanceOf(ChatNotFoundException.class);
    }

    @Test
    void getLinksShouldReturnAllLinksWhenTagNull() {
        // ARRANGE
        when(repositoryFacade.existsById(chatId)).thenReturn(true);
        Link link1 = new Link("url1");
        Link link2 = new Link("url2");
        List<Subscription> subs =
                List.of(new Subscription(chatId, link1, Set.of("work")), new Subscription(chatId, link2, Set.of()));
        when(repositoryFacade.findByChatId(chatId)).thenReturn(subs);

        // ACT
        List<LinkServiceData> result = linkService.getLinks(chatId);

        // ASSERT
        assertThat(result).hasSize(2);
    }

    @Test
    void addLinkShouldThrowChatNotFoundExceptionWhenChatNotFound() {
        // ARRANGE
        when(repositoryFacade.findById(chatId)).thenReturn(Optional.empty());

        // ACT & ASSERT
        assertThatThrownBy(() -> linkService.addLink(chatId, url, tags)).isInstanceOf(ChatNotFoundException.class);
    }

    @Test
    void addLinkShouldThrowUnsupportedLinkExceptionWhenNoCheckerSupports() {
        // ARRANGE
        when(repositoryFacade.findById(chatId)).thenReturn(Optional.of(new Chat(chatId)));
        when(linkCheckerWrapper.isSupported(url)).thenReturn(false);

        // ACT & ASSERT
        assertThatThrownBy(() -> linkService.addLink(chatId, url, tags)).isInstanceOf(UnsupportedLinkException.class);
    }

    @Test
    void addLinkShouldThrowLinkAlreadyExistsExceptionWhenAlreadyTracked() {
        // ARRANGE
        when(repositoryFacade.findById(chatId)).thenReturn(Optional.of(new Chat(chatId)));
        when(linkCheckerWrapper.isSupported(url)).thenReturn(true);
        when(repositoryFacade.existsSubscription(chatId, url)).thenReturn(true);

        // ACT & ASSERT
        assertThatThrownBy(() -> linkService.addLink(chatId, url, tags)).isInstanceOf(LinkAlreadyExistsException.class);
    }

    @Test
    void addLinkShouldCreateNewLinkAndSubscriptionWhenNew() {
        // ARRANGE
        when(repositoryFacade.findById(chatId)).thenReturn(Optional.of(new Chat(chatId)));
        when(linkCheckerWrapper.isSupported(url)).thenReturn(true);
        when(repositoryFacade.existsSubscription(chatId, url)).thenReturn(false);

        Link savedLink = new Link(url);
        savedLink.setId(1L);
        when(repositoryFacade.save(any(Link.class))).thenReturn(savedLink);
        doNothing().when(repositoryFacade).save(any(Subscription.class));

        // ACT
        LinkServiceData result = linkService.addLink(chatId, url, tags);

        // ASSERT
        assertThat(result).isNotNull();
        assertThat(result.url()).isEqualTo(url);
        verify(repositoryFacade, times(1)).save(any(Link.class));
        verify(repositoryFacade, times(1)).save(any(Subscription.class));
    }

    @Test
    void removeLinkShouldThrowChatNotFoundExceptionWhenChatNotFound() {
        // ARRANGE
        when(repositoryFacade.existsById(chatId)).thenReturn(false);

        // ACT & ASSERT
        assertThatThrownBy(() -> linkService.removeLink(chatId, url)).isInstanceOf(ChatNotFoundException.class);
    }

    @Test
    void removeLinkShouldDeleteSubscriptionAndLinkWhenLinkHasNoOtherSubscriptions() {
        // ARRANGE
        when(repositoryFacade.existsById(chatId)).thenReturn(true);
        Link link = new Link(url);
        when(repositoryFacade.findByUrl(url)).thenReturn(Optional.of(link));
        when(repositoryFacade.findByLink(link)).thenReturn(List.of());

        // ACT
        linkService.removeLink(chatId, url);

        // ASSERT
        verify(repositoryFacade).delete(chatId, url);
        verify(repositoryFacade).deleteByUrl(url);
    }

    @Test
    void removeLinkShouldDeleteSubscriptionOnlyWhenLinkHasOtherSubscriptions() {
        // ARRANGE
        when(repositoryFacade.existsById(chatId)).thenReturn(true);
        Link link = new Link(url);
        when(repositoryFacade.findByUrl(url)).thenReturn(Optional.of(link));
        when(repositoryFacade.findByLink(link)).thenReturn(List.of(new Subscription(2L, link, Set.of())));

        // ACT
        linkService.removeLink(chatId, url);

        // ASSERT
        verify(repositoryFacade).delete(chatId, url);
        verify(repositoryFacade, never()).deleteByUrl(url);
    }

    @Test
    void removeLinkShouldDoNothingWhenLinkNotFound() {
        // ARRANGE
        when(repositoryFacade.existsById(chatId)).thenReturn(true);
        when(repositoryFacade.findByUrl(url)).thenReturn(Optional.empty());

        // ACT
        linkService.removeLink(chatId, url);

        // ASSERT
        verify(repositoryFacade).delete(chatId, url);
        verify(repositoryFacade, never()).deleteByUrl(anyString());
    }

    @Test
    void getAllLinksShouldReturnAllLinks() {
        // ACT
        linkService.getAllLinks(pageable);

        // ASSERT
        verify(repositoryFacade).findAllLinks(pageable);
    }
}
