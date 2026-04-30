package backend.academy.linktracker.scrapper.service;

import backend.academy.linktracker.scrapper.client.LinkCheckerWrapper;
import backend.academy.linktracker.scrapper.dto.response.LinkResponse;
import backend.academy.linktracker.scrapper.exception.ChatNotFoundException;
import backend.academy.linktracker.scrapper.exception.LinkAlreadyExistsException;
import backend.academy.linktracker.scrapper.exception.UnsupportedLinkException;
import backend.academy.linktracker.scrapper.model.Link;
import backend.academy.linktracker.scrapper.model.Subscription;
import java.util.Collection;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;
import backend.academy.linktracker.scrapper.repository.RepositoryFacade;
import org.springframework.stereotype.Service;

@Service
public class LinkService {
    private final RepositoryFacade repositoryFacade;
    private final LinkCheckerWrapper linkCheckerWrapper;

    public LinkService(
            RepositoryFacade repositoryFacade,
            LinkCheckerWrapper linkCheckerWrapper) {
        this.repositoryFacade = repositoryFacade;
        this.linkCheckerWrapper = linkCheckerWrapper;
    }

    public List<LinkResponse> getLinks(Long chatId, String tag) {
        if (!repositoryFacade.existsById(chatId)) {
            throw new ChatNotFoundException(chatId);
        }
        return repositoryFacade.findByChatId(chatId).stream()
                .filter(sub -> tag == null || sub.getTags().contains(tag))
                .map(sub ->
                        new LinkResponse(sub.getLink().getId(), sub.getLink().getUrl(), sub.getTags()))
                .collect(Collectors.toList());
    }

    public Link addLink(Long chatId, String url, Set<String> tags) {
        repositoryFacade.findById(chatId).orElseThrow(() -> new ChatNotFoundException(chatId));

        boolean supported = linkCheckerWrapper.isSupported(url);
        if (!supported) {
            throw new UnsupportedLinkException(url);
        }

        boolean alreadyTracked = repositoryFacade.findByChatId(chatId).stream()
                .anyMatch(sub -> sub.getLink().getUrl().equals(url));
        if (alreadyTracked) {
            throw new LinkAlreadyExistsException(url);
        }

        Link link = repositoryFacade.findByUrl(url).orElseGet(() -> repositoryFacade.save(new Link(url)));

        Subscription subscription = new Subscription(chatId, link, tags);
        repositoryFacade.save(subscription);

        return link;
    }

    public void removeLink(Long chatId, String url) {
        if (!repositoryFacade.existsById(chatId)) {
            throw new ChatNotFoundException(chatId);
        }
        repositoryFacade.delete(chatId, url);

        Link link = repositoryFacade.findByUrl(url).orElse(null);
        if (link != null) {
            List<Subscription> remaining = repositoryFacade.findByLink(link);
            if (remaining.isEmpty()) {
                repositoryFacade.deleteByUrl(url);
            }
        }
    }

    public Collection<Link> getAllLinks() {
        return repositoryFacade.findAllLinks();
    }

    public void updateLink(Link link) {
        repositoryFacade.save(link);
    }
}
