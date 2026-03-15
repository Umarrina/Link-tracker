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
import backend.academy.linktracker.scrapper.repository.ChatRepository;
import backend.academy.linktracker.scrapper.repository.LinkRepository;
import backend.academy.linktracker.scrapper.repository.SubscriptionRepository;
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
    private ChatRepository chatRepository;

    @Mock
    private LinkRepository linkRepository;

    @Mock
    private SubscriptionRepository subscriptionRepository;

    @Mock
    private LinkChecker linkChecker;

    private LinkService linkService;

    private final Long chatId = 1L;
    private final String url = "https://github.com/owner/repo";
    private final Set<String> tags = Set.of("work");

    @BeforeEach
    void setUp() {
        // Явно создаём сервис с моком linkChecker в списке
        linkService = new LinkService(chatRepository, linkRepository, subscriptionRepository, List.of(linkChecker));
    }

    // ---------- getLinks ----------
    @Test
    void getLinks_shouldThrowChatNotFoundException_whenChatNotFound() {
        when(chatRepository.existsById(chatId)).thenReturn(false);
        assertThatThrownBy(() -> linkService.getLinks(chatId, null))
            .isInstanceOf(ChatNotFoundException.class);
    }

    @Test
    void getLinks_shouldReturnAllLinks_whenTagNull() {
        when(chatRepository.existsById(chatId)).thenReturn(true);
        Link link1 = new Link("url1");
        Link link2 = new Link("url2");
        List<Subscription> subs = List.of(
            new Subscription(chatId, link1, Set.of("work")),
            new Subscription(chatId, link2, Set.of())
        );
        when(subscriptionRepository.findByChatId(chatId)).thenReturn(subs);

        List<LinkResponse> result = linkService.getLinks(chatId, null);

        assertThat(result).hasSize(2);
    }

    @Test
    void getLinks_shouldFilterByTag() {
        when(chatRepository.existsById(chatId)).thenReturn(true);
        Link link1 = new Link("url1");
        Link link2 = new Link("url2");
        List<Subscription> subs = List.of(
            new Subscription(chatId, link1, Set.of("work")),
            new Subscription(chatId, link2, Set.of("hobby"))
        );
        when(subscriptionRepository.findByChatId(chatId)).thenReturn(subs);

        List<LinkResponse> result = linkService.getLinks(chatId, "work");

        assertThat(result).hasSize(1);
        assertThat(result.get(0).url()).isEqualTo("url1");
        assertThat(result.get(0).tags()).containsExactly("work");
    }

    // ---------- addLink ----------
    @Test
    void addLink_shouldThrowChatNotFoundException_whenChatNotFound() {
        when(chatRepository.findById(chatId)).thenReturn(Optional.empty());
        assertThatThrownBy(() -> linkService.addLink(chatId, url, tags))
            .isInstanceOf(ChatNotFoundException.class);
    }

    @Test
    void addLink_shouldThrowUnsupportedLinkException_whenNoCheckerSupports() {
        when(chatRepository.findById(chatId)).thenReturn(Optional.of(new Chat(chatId)));
        when(linkChecker.supports(url)).thenReturn(false);
        assertThatThrownBy(() -> linkService.addLink(chatId, url, tags))
            .isInstanceOf(UnsupportedLinkException.class);
    }

    @Test
    void addLink_shouldThrowLinkAlreadyExistsException_whenAlreadyTracked() {
        when(chatRepository.findById(chatId)).thenReturn(Optional.of(new Chat(chatId)));
        when(linkChecker.supports(url)).thenReturn(true);
        Link existingLink = new Link(url);
        when(subscriptionRepository.findByChatId(chatId)).thenReturn(
            List.of(new Subscription(chatId, existingLink, tags))
        );

        assertThatThrownBy(() -> linkService.addLink(chatId, url, tags))
            .isInstanceOf(LinkAlreadyExistsException.class);
    }

    @Test
    void addLink_shouldCreateNewLinkAndSubscription_whenNew() {
        when(chatRepository.findById(chatId)).thenReturn(Optional.of(new Chat(chatId)));
        when(linkChecker.supports(url)).thenReturn(true);
        when(subscriptionRepository.findByChatId(chatId)).thenReturn(List.of());
        when(linkRepository.findByUrl(url)).thenReturn(Optional.empty());
        Link newLink = new Link(url);
        when(linkRepository.save(any(Link.class))).thenReturn(newLink);

        Link result = linkService.addLink(chatId, url, tags);

        assertThat(result).isNotNull();
        verify(linkRepository).save(any(Link.class));
        verify(subscriptionRepository).save(any(Subscription.class));
    }

    // ---------- removeLink ----------
    @Test
    void removeLink_shouldThrowChatNotFoundException_whenChatNotFound() {
        when(chatRepository.existsById(chatId)).thenReturn(false);
        assertThatThrownBy(() -> linkService.removeLink(chatId, url))
            .isInstanceOf(ChatNotFoundException.class);
    }

    @Test
    void removeLink_shouldDeleteSubscriptionAndLink_whenLinkHasNoOtherSubscriptions() {
        when(chatRepository.existsById(chatId)).thenReturn(true);
        Link link = new Link(url);
        when(linkRepository.findByUrl(url)).thenReturn(Optional.of(link));
        when(subscriptionRepository.findByLink(link)).thenReturn(List.of());

        linkService.removeLink(chatId, url);

        verify(subscriptionRepository).delete(chatId, url);
        verify(linkRepository).deleteByUrl(url);
    }

    @Test
    void removeLink_shouldDeleteSubscriptionOnly_whenLinkHasOtherSubscriptions() {
        when(chatRepository.existsById(chatId)).thenReturn(true);
        Link link = new Link(url);
        when(linkRepository.findByUrl(url)).thenReturn(Optional.of(link));
        when(subscriptionRepository.findByLink(link)).thenReturn(List.of(new Subscription(2L, link, Set.of())));

        linkService.removeLink(chatId, url);

        verify(subscriptionRepository).delete(chatId, url);
        verify(linkRepository, never()).deleteByUrl(url);
    }

    @Test
    void removeLink_shouldDoNothing_whenLinkNotFound() {
        when(chatRepository.existsById(chatId)).thenReturn(true);
        when(linkRepository.findByUrl(url)).thenReturn(Optional.empty());

        linkService.removeLink(chatId, url);

        verify(subscriptionRepository).delete(chatId, url);
        verify(linkRepository, never()).deleteByUrl(anyString());
    }

    // ---------- getAllLinks ----------
    @Test
    void getAllLinks_shouldReturnAllLinks() {
        linkService.getAllLinks();
        verify(linkRepository).findAll();
    }
}
