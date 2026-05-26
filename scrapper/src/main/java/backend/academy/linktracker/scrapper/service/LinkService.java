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
import java.sql.Timestamp;
import java.time.Instant;
import java.util.Collection;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;
import lombok.RequiredArgsConstructor;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class LinkService {

    private final RepositoryFacade repositoryFacade;
    private final LinkCheckerWrapper linkCheckerWrapper;
    private final LinkMapper mapper;

    @Cacheable(value = "userLinks", key = "#chatId")
    public List<LinkServiceData> getLinks(Long chatId) {
        if (!repositoryFacade.existsById(chatId)) throw new ChatNotFoundException(chatId);
        return repositoryFacade.findByChatId(chatId).stream()
                .map(mapper::toDomain)
                .collect(Collectors.toList());
    }

    @Transactional
    @CacheEvict(value = "userLinks", key = "#chatId")
    public LinkServiceData addLink(Long chatId, String url, Set<String> tags) {
        repositoryFacade.findById(chatId).orElseThrow(() -> new ChatNotFoundException(chatId));

        if (!linkCheckerWrapper.isSupported(url)) {
            throw new UnsupportedLinkException(url);
        }

        if (repositoryFacade.existsSubscription(chatId, url)) {
            throw new LinkAlreadyExistsException(url);
        }

        Link linkEntity = new Link(url);
        linkEntity.setLastUpdated(Timestamp.from(Instant.now()));
        Link savedLink = repositoryFacade.save(linkEntity);

        Subscription subscription = new Subscription(chatId, savedLink, tags);
        repositoryFacade.save(subscription);

        return new LinkServiceData(savedLink.getId(), savedLink.getUrl(), savedLink.getLastUpdated(), tags, chatId);
    }

    @Transactional
    @CacheEvict(value = "userLinks", key = "#chatId")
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

    public Collection<Link> getAllLinks(Pageable pageable) {
        return repositoryFacade.findAllLinks(pageable);
    }

    @Transactional
    public void updateLastUpdated(Link link) {
        repositoryFacade.save(link);
    }
}
