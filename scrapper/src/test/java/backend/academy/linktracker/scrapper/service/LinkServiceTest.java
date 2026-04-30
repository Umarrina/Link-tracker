package backend.academy.linktracker.scrapper.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

import backend.academy.linktracker.scrapper.client.LinkCheckerWrapper;
import backend.academy.linktracker.scrapper.dto.response.LinkResponse;
import backend.academy.linktracker.scrapper.exception.ChatNotFoundException;
import backend.academy.linktracker.scrapper.exception.LinkAlreadyExistsException;
import backend.academy.linktracker.scrapper.exception.UnsupportedLinkException;
import backend.academy.linktracker.scrapper.model.Chat;
import backend.academy.linktracker.scrapper.model.Link;
import backend.academy.linktracker.scrapper.model.Subscription;
import backend.academy.linktracker.scrapper.repository.RepositoryFacade;
import backend.academy.linktracker.scrapper.repository.inMemory.ChatRepositoryInMemory;
import backend.academy.linktracker.scrapper.repository.inMemory.LinkRepositoryInMemory;
import backend.academy.linktracker.scrapper.repository.inMemory.SubscriptionRepositoryInMemory;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class LinkServiceTest {

    @Mock
    private RepositoryFacade repositoryFacade;

    @Mock
    private LinkCheckerWrapper linkCheckerWrapper;

    private LinkService linkService;

    private final Long chatId = 1L;
    private final String url = "https://github.com/owner/repo";
    private final Set<String> tags = Set.of("work");

    @BeforeEach
    void setUp() {
        // ARRANGE
        linkService = new LinkService(
                repositoryFacade, linkCheckerWrapper);
    }

    @Test
    void getLinks_shouldThrowChatNotFoundException_whenChatNotFound() {
        // ARRANGE
        when(repositoryFacade.existsById(chatId)).thenReturn(false);

        // ACT & ASSERT
        assertThatThrownBy(() -> linkService.getLinks(chatId, null)).isInstanceOf(ChatNotFoundException.class);
    }

    @Test
    void getLinks_shouldReturnAllLinks_whenTagNull() {
        // ARRANGE
        when(repositoryFacade.existsById(chatId)).thenReturn(true);
        Link link1 = new Link("url1");
        Link link2 = new Link("url2");
        List<Subscription> subs =
                List.of(new Subscription(chatId, link1, Set.of("work")), new Subscription(chatId, link2, Set.of()));
        when(repositoryFacade.findByChatId(chatId)).thenReturn(subs);

        // ACT
        List<LinkResponse> result = linkService.getLinks(chatId, null);

        // ASSERT
        assertThat(result).hasSize(2);
    }

    @Test
    void getLinks_shouldFilterByTag() {
        // ARRANGE
        when(repositoryFacade.existsById(chatId)).thenReturn(true);
        Link link1 = new Link("url1");
        Link link2 = new Link("url2");
        List<Subscription> subs = List.of(
                new Subscription(chatId, link1, Set.of("work")), new Subscription(chatId, link2, Set.of("hobby")));
        when(repositoryFacade.findByChatId(chatId)).thenReturn(subs);

        // ACT
        List<LinkResponse> result = linkService.getLinks(chatId, "work");

        // ASSERT
        assertThat(result).hasSize(1);
        assertThat(result.get(0).url()).isEqualTo("url1");
        assertThat(result.get(0).tags()).containsExactly("work");
    }

    @Test
    void addLink_shouldThrowChatNotFoundException_whenChatNotFound() {
        // ARRANGE
        when(repositoryFacade.findById(chatId)).thenReturn(Optional.empty());

        // ACT & ASSERT
        assertThatThrownBy(() -> linkService.addLink(chatId, url, tags)).isInstanceOf(ChatNotFoundException.class);
    }

    @Test
    void addLink_shouldThrowUnsupportedLinkException_whenNoCheckerSupports() {
        // ARRANGE
        when(repositoryFacade.findById(chatId)).thenReturn(Optional.of(new Chat(chatId)));
        when(linkCheckerWrapper.isSupported(url)).thenReturn(false);

        // ACT & ASSERT
        assertThatThrownBy(() -> linkService.addLink(chatId, url, tags)).isInstanceOf(UnsupportedLinkException.class);
    }

    @Test
    void addLink_shouldThrowLinkAlreadyExistsException_whenAlreadyTracked() {
        // ARRANGE
        when(repositoryFacade.findById(chatId)).thenReturn(Optional.of(new Chat(chatId)));
        when(linkCheckerWrapper.isSupported(url)).thenReturn(true);
        Link existingLink = new Link(url);
        when(repositoryFacade.findByChatId(chatId))
                .thenReturn(List.of(new Subscription(chatId, existingLink, tags)));

        // ACT & ASSERT
        assertThatThrownBy(() -> linkService.addLink(chatId, url, tags)).isInstanceOf(LinkAlreadyExistsException.class);
    }

    @Test
    void addLink_shouldCreateNewLinkAndSubscription_whenNew() {
        // ARRANGE
        when(repositoryFacade.findById(chatId)).thenReturn(Optional.of(new Chat(chatId)));
        when(linkCheckerWrapper.isSupported(url)).thenReturn(true);
        when(repositoryFacade.findByChatId(chatId)).thenReturn(List.of());
        when(repositoryFacade.findByUrl(url)).thenReturn(Optional.empty());
        Link newLink = new Link(url);
        when(repositoryFacade.save(any(Link.class))).thenReturn(newLink);

        // ACT
        Link result = linkService.addLink(chatId, url, tags);

        // ASSERT
        assertThat(result).isNotNull();
        verify(repositoryFacade).save(any(Link.class));
        verify(repositoryFacade).save(any(Subscription.class));
    }

    @Test
    void removeLink_shouldThrowChatNotFoundException_whenChatNotFound() {
        // ARRANGE
        when(repositoryFacade.existsById(chatId)).thenReturn(false);

        // ACT & ASSERT
        assertThatThrownBy(() -> linkService.removeLink(chatId, url)).isInstanceOf(ChatNotFoundException.class);
    }

    @Test
    void removeLink_shouldDeleteSubscriptionAndLink_whenLinkHasNoOtherSubscriptions() {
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
    void removeLink_shouldDeleteSubscriptionOnly_whenLinkHasOtherSubscriptions() {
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
    void removeLink_shouldDoNothing_whenLinkNotFound() {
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
    void getAllLinks_shouldReturnAllLinks() {
        // ACT
        linkService.getAllLinks();

        // ASSERT
        verify(repositoryFacade).findAllLinks();
    }
}
