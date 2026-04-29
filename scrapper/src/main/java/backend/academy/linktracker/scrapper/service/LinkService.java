package backend.academy.linktracker.scrapper.service;

import backend.academy.linktracker.scrapper.client.LinkCheckerWrapper;
import backend.academy.linktracker.scrapper.dto.response.LinkResponse;
import backend.academy.linktracker.scrapper.exception.ChatNotFoundException;
import backend.academy.linktracker.scrapper.exception.LinkAlreadyExistsException;
import backend.academy.linktracker.scrapper.exception.UnsupportedLinkException;
import backend.academy.linktracker.scrapper.model.Link;
import backend.academy.linktracker.scrapper.model.Subscription;
import backend.academy.linktracker.scrapper.repository.ChatRepository;
import backend.academy.linktracker.scrapper.repository.LinkRepository;
import backend.academy.linktracker.scrapper.repository.SubscriptionRepository;
import java.util.Collection;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;
import org.springframework.stereotype.Service;

@Service
public class LinkService {
    private final ChatRepository chatRepository;
    private final LinkRepository linkRepository;
    private final SubscriptionRepository subscriptionRepository;
    private final LinkCheckerWrapper linkCheckerWrapper;

    public LinkService(
            ChatRepository chatRepository,
            LinkRepository linkRepository,
            SubscriptionRepository subscriptionRepository,
            LinkCheckerWrapper linkCheckerWrapper) {
        this.chatRepository = chatRepository;
        this.linkRepository = linkRepository;
        this.subscriptionRepository = subscriptionRepository;
        this.linkCheckerWrapper = linkCheckerWrapper;
    }

    public List<LinkResponse> getLinks(Long chatId, String tag) {
        if (!chatRepository.existsById(chatId)) {
            throw new ChatNotFoundException(chatId);
        }
        return subscriptionRepository.findByChatId(chatId).stream()
                .filter(sub -> tag == null || sub.getTags().contains(tag))
                .map(sub ->
                        new LinkResponse(sub.getLink().getId(), sub.getLink().getUrl(), sub.getTags()))
                .collect(Collectors.toList());
    }

    public Link addLink(Long chatId, String url, Set<String> tags) {
        chatRepository.findById(chatId).orElseThrow(() -> new ChatNotFoundException(chatId));

        boolean supported = linkCheckerWrapper.isSupported(url);
        if (!supported) {
            throw new UnsupportedLinkException(url);
        }

        boolean alreadyTracked = subscriptionRepository.findByChatId(chatId).stream()
                .anyMatch(sub -> sub.getLink().getUrl().equals(url));
        if (alreadyTracked) {
            throw new LinkAlreadyExistsException(url);
        }

        Link link = linkRepository.findByUrl(url).orElseGet(() -> linkRepository.save(new Link(url)));

        Subscription subscription = new Subscription(chatId, link, tags);
        subscriptionRepository.save(subscription);

        return link;
    }

    public void removeLink(Long chatId, String url) {
        if (!chatRepository.existsById(chatId)) {
            throw new ChatNotFoundException(chatId);
        }
        subscriptionRepository.delete(chatId, url);

        Link link = linkRepository.findByUrl(url).orElse(null);
        if (link != null) {
            List<Subscription> remaining = subscriptionRepository.findByLink(link);
            if (remaining.isEmpty()) {
                linkRepository.deleteByUrl(url);
            }
        }
    }

    public Collection<Link> getAllLinks() {
        return linkRepository.findAll();
    }

    public void updateLink(Link link) {
        linkRepository.save(link);
    }
}
