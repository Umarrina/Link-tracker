package backend.academy.linktracker.scrapper.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

import backend.academy.linktracker.scrapper.client.LinkChecker;
import backend.academy.linktracker.scrapper.dto.response.LinkResponse;
import backend.academy.linktracker.scrapper.exception.ChatNotFoundException;
import backend.academy.linktracker.scrapper.exception.LinkAlreadyExistsException;
import backend.academy.linktracker.scrapper.exception.UnsupportedLinkException;
import backend.academy.linktracker.scrapper.model.Chat;
import backend.academy.linktracker.scrapper.model.Link;
import backend.academy.linktracker.scrapper.model.Subscription;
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
    private ChatRepositoryInMemory chatRepositoryInMemory;

    @Mock
    private LinkRepositoryInMemory linkRepositoryInMemory;

    @Mock
    private SubscriptionRepositoryInMemory subscriptionRepositoryInMemory;

    @Mock
    private LinkChecker linkChecker;

    private LinkService linkService;

    private final Long chatId = 1L;
    private final String url = "https://github.com/owner/repo";
    private final Set<String> tags = Set.of("work");

    @BeforeEach
    void setUp() {
        // ARRANGE
        linkService = new LinkService(
            chatRepositoryInMemory, linkRepositoryInMemory, subscriptionRepositoryInMemory, List.of(linkChecker));
    }

    @Test
    void getLinks_shouldThrowChatNotFoundException_whenChatNotFound() {
        // ARRANGE
        when(chatRepositoryInMemory.existsById(chatId)).thenReturn(false);

        // ACT & ASSERT
        assertThatThrownBy(() -> linkService.getLinks(chatId, null))
            .isInstanceOf(ChatNotFoundException.class);
    }

    @Test
    void getLinks_shouldReturnAllLinks_whenTagNull() {
        // ARRANGE
        when(chatRepositoryInMemory.existsById(chatId)).thenReturn(true);
        Link link1 = new Link("url1");
        Link link2 = new Link("url2");
        List<Subscription> subs = List.of(
            new Subscription(chatId, link1, Set.of("work")),
            new Subscription(chatId, link2, Set.of()));
        when(subscriptionRepositoryInMemory.findByChatId(chatId)).thenReturn(subs);

        // ACT
        List<LinkResponse> result = linkService.getLinks(chatId, null);

        // ASSERT
        assertThat(result).hasSize(2);
    }

    @Test
    void getLinks_shouldFilterByTag() {
        // ARRANGE
        when(chatRepositoryInMemory.existsById(chatId)).thenReturn(true);
        Link link1 = new Link("url1");
        Link link2 = new Link("url2");
        List<Subscription> subs = List.of(
            new Subscription(chatId, link1, Set.of("work")),
            new Subscription(chatId, link2, Set.of("hobby")));
        when(subscriptionRepositoryInMemory.findByChatId(chatId)).thenReturn(subs);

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
        when(chatRepositoryInMemory.findById(chatId)).thenReturn(Optional.empty());

        // ACT & ASSERT
        assertThatThrownBy(() -> linkService.addLink(chatId, url, tags))
            .isInstanceOf(ChatNotFoundException.class);
    }

    @Test
    void addLink_shouldThrowUnsupportedLinkException_whenNoCheckerSupports() {
        // ARRANGE
        when(chatRepositoryInMemory.findById(chatId)).thenReturn(Optional.of(new Chat(chatId)));
        when(linkChecker.supports(url)).thenReturn(false);

        // ACT & ASSERT
        assertThatThrownBy(() -> linkService.addLink(chatId, url, tags))
            .isInstanceOf(UnsupportedLinkException.class);
    }

    @Test
    void addLink_shouldThrowLinkAlreadyExistsException_whenAlreadyTracked() {
        // ARRANGE
        when(chatRepositoryInMemory.findById(chatId)).thenReturn(Optional.of(new Chat(chatId)));
        when(linkChecker.supports(url)).thenReturn(true);
        Link existingLink = new Link(url);
        when(subscriptionRepositoryInMemory.findByChatId(chatId))
            .thenReturn(List.of(new Subscription(chatId, existingLink, tags)));

        // ACT & ASSERT
        assertThatThrownBy(() -> linkService.addLink(chatId, url, tags))
            .isInstanceOf(LinkAlreadyExistsException.class);
    }

    @Test
    void addLink_shouldCreateNewLinkAndSubscription_whenNew() {
        // ARRANGE
        when(chatRepositoryInMemory.findById(chatId)).thenReturn(Optional.of(new Chat(chatId)));
        when(linkChecker.supports(url)).thenReturn(true);
        when(subscriptionRepositoryInMemory.findByChatId(chatId)).thenReturn(List.of());
        when(linkRepositoryInMemory.findByUrl(url)).thenReturn(Optional.empty());
        Link newLink = new Link(url);
        when(linkRepositoryInMemory.save(any(Link.class))).thenReturn(newLink);

        // ACT
        Link result = linkService.addLink(chatId, url, tags);

        // ASSERT
        assertThat(result).isNotNull();
        verify(linkRepositoryInMemory).save(any(Link.class));
        verify(subscriptionRepositoryInMemory).save(any(Subscription.class));
    }

    @Test
    void removeLink_shouldThrowChatNotFoundException_whenChatNotFound() {
        // ARRANGE
        when(chatRepositoryInMemory.existsById(chatId)).thenReturn(false);

        // ACT & ASSERT
        assertThatThrownBy(() -> linkService.removeLink(chatId, url))
            .isInstanceOf(ChatNotFoundException.class);
    }

    @Test
    void removeLink_shouldDeleteSubscriptionAndLink_whenLinkHasNoOtherSubscriptions() {
        // ARRANGE
        when(chatRepositoryInMemory.existsById(chatId)).thenReturn(true);
        Link link = new Link(url);
        when(linkRepositoryInMemory.findByUrl(url)).thenReturn(Optional.of(link));
        when(subscriptionRepositoryInMemory.findByLink(link)).thenReturn(List.of());

        // ACT
        linkService.removeLink(chatId, url);

        // ASSERT
        verify(subscriptionRepositoryInMemory).delete(chatId, url);
        verify(linkRepositoryInMemory).deleteByUrl(url);
    }

    @Test
    void removeLink_shouldDeleteSubscriptionOnly_whenLinkHasOtherSubscriptions() {
        // ARRANGE
        when(chatRepositoryInMemory.existsById(chatId)).thenReturn(true);
        Link link = new Link(url);
        when(linkRepositoryInMemory.findByUrl(url)).thenReturn(Optional.of(link));
        when(subscriptionRepositoryInMemory.findByLink(link)).thenReturn(List.of(new Subscription(2L, link, Set.of())));

        // ACT
        linkService.removeLink(chatId, url);

        // ASSERT
        verify(subscriptionRepositoryInMemory).delete(chatId, url);
        verify(linkRepositoryInMemory, never()).deleteByUrl(url);
    }

    @Test
    void removeLink_shouldDoNothing_whenLinkNotFound() {
        // ARRANGE
        when(chatRepositoryInMemory.existsById(chatId)).thenReturn(true);
        when(linkRepositoryInMemory.findByUrl(url)).thenReturn(Optional.empty());

        // ACT
        linkService.removeLink(chatId, url);

        // ASSERT
        verify(subscriptionRepositoryInMemory).delete(chatId, url);
        verify(linkRepositoryInMemory, never()).deleteByUrl(anyString());
    }

    @Test
    void getAllLinks_shouldReturnAllLinks() {
        // ACT
        linkService.getAllLinks();

        // ASSERT
        verify(linkRepositoryInMemory).findAll();
    }
}
