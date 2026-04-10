package backend.academy.linktracker.scrapper.repository.adapters;

import backend.academy.linktracker.scrapper.model.Link;
import backend.academy.linktracker.scrapper.orm.entity.LinkEntity;
import backend.academy.linktracker.scrapper.repository.LinkRepository;
import backend.academy.linktracker.scrapper.repository.jpa.LinkRepositoryJPA;
import java.util.Collection;
import java.util.Optional;
import java.util.stream.Collectors;
import org.springframework.data.domain.Pageable;
import org.springframework.transaction.annotation.Transactional;

public class LinkRepositoryJPAAdapter implements LinkRepository {

    private final LinkRepositoryJPA linkRepository;

    public LinkRepositoryJPAAdapter(LinkRepositoryJPA linkRepository) {
        this.linkRepository = linkRepository;
    }

    @Override
    public Link save(Link link) {
        Optional<LinkEntity> existing = linkRepository.findByUrl(link.getUrl());
        LinkEntity entity;
        if (existing.isPresent()) {
            entity = existing.orElseThrow(() -> new RuntimeException("Link not found: " + link.getUrl()));
            entity.setLastUpdated(link.getLastUpdated());
        } else {
            entity = new LinkEntity(link.getUrl());
            entity.setLastUpdated(link.getLastUpdated());
        }
        LinkEntity saved = linkRepository.save(entity);
        link.setId(saved.getId());
        link.setLastUpdated(saved.getLastUpdated());
        return link;
    }

    @Override
    public Optional<Link> findByUrl(String url) {
        return linkRepository.findByUrl(url).map(entity -> {
            Link link = new Link(entity.getUrl());
            link.setId(entity.getId());
            link.setLastUpdated(entity.getLastUpdated());
            return link;
        });
    }

    @Override
    public Collection<Link> findAll(Pageable pageable) {
        return linkRepository.findAll(pageable).stream()
                .map(entity -> {
                    Link link = new Link(entity.getUrl());
                    link.setId(entity.getId());
                    link.setLastUpdated(entity.getLastUpdated());
                    return link;
                })
                .collect(Collectors.toList());
    }

    @Override
    public boolean existsByUrl(String url) {
        return linkRepository.existsByUrl(url);
    }

    @Override
    @Transactional
    public void deleteByUrl(String url) {
        linkRepository.findByUrl(url).ifPresent(linkRepository::delete);
    }
}
