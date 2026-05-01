package backend.academy.linktracker.scrapper.service;

import backend.academy.linktracker.scrapper.client.LinkCheckerWrapper;
import backend.academy.linktracker.scrapper.exception.ChatNotFoundException;
import backend.academy.linktracker.scrapper.exception.LinkAlreadyExistsException;
import backend.academy.linktracker.scrapper.exception.UnsupportedLinkException;
import backend.academy.linktracker.scrapper.model.Link;
import backend.academy.linktracker.scrapper.model.Subscription;
import backend.academy.linktracker.scrapper.repository.RepositoryFacade;
import backend.academy.linktracker.scrapper.service.mapper.LinkMapper;
import backend.academy.linktracker.scrapper.service.model.LinkServiceData;
import org.springframework.stereotype.Service;

import java.util.Collection;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

@Service
public class LinkService {

    private final RepositoryFacade repositoryFacade;
    private final LinkCheckerWrapper linkCheckerWrapper;
    private final LinkMapper mapper;

    public LinkService(RepositoryFacade repositoryFacade,
                       LinkCheckerWrapper linkCheckerWrapper,
                       LinkMapper mapper) {
        this.repositoryFacade = repositoryFacade;
        this.linkCheckerWrapper = linkCheckerWrapper;
        this.mapper = mapper;
    }

    public List<LinkServiceData> getLinks(Long chatId, String tag) {
        if (!repositoryFacade.existsById(chatId)) {
            throw new ChatNotFoundException(chatId);
        }
        return repositoryFacade.findByChatId(chatId).stream()
            .filter(sub -> tag == null || sub.getTags().contains(tag))
            .map(mapper::toDomain)
            .collect(Collectors.toList());
    }

    public LinkServiceData addLink(Long chatId, String url, Set<String> tags) {
        repositoryFacade.findById(chatId)
            .orElseThrow(() -> new ChatNotFoundException(chatId));

        if (!linkCheckerWrapper.isSupported(url)) {
            throw new UnsupportedLinkException(url);
        }

        boolean alreadyTracked = repositoryFacade.findByChatId(chatId).stream()
            .anyMatch(sub -> sub.getLink().getUrl().equals(url));
        if (alreadyTracked) {
            throw new LinkAlreadyExistsException(url);
        }

        LinkServiceData domain = new LinkServiceData(null, url, null, tags, chatId);
        Link linkEntity = mapper.toEntity(domain);
        Link savedLink = repositoryFacade.save(linkEntity);
        Subscription subscription = mapper.toSubscriptionEntity(domain, savedLink);
        repositoryFacade.save(subscription);

        return new LinkServiceData(
            savedLink.getId(),
            savedLink.getUrl(),
            savedLink.getLastUpdated(),
            tags,
            chatId
        );
    }

    public void removeLink(Long chatId, String url) {
        if (!repositoryFacade.existsById(chatId)) {
            throw new ChatNotFoundException(chatId);
        }
        repositoryFacade.delete(chatId, url);
        repositoryFacade.findByUrl(url).ifPresent(link -> {
            if (repositoryFacade.findByLink(link).isEmpty()) {
                repositoryFacade.deleteByUrl(url);
            }
        });
    }

    public Collection<Link> getAllLinks() {
        return repositoryFacade.findAllLinks();
    }

    public void updateLink(Link link) {
        repositoryFacade.save(link);
    }
}
