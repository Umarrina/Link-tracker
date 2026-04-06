package backend.academy.linktracker.scrapper.repository.inMemory;

import backend.academy.linktracker.scrapper.model.Link;
import backend.academy.linktracker.scrapper.repository.LinkRepository;
import java.util.Collection;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Repository;

//@Repository
public class LinkRepositoryInMemory implements LinkRepository {
    private final Map<String, Link> links = new ConcurrentHashMap<>();

    public Link save(Link link) {
        links.put(link.getUrl(), link);
        return link;
    }

    public Optional<Link> findByUrl(String url) {
        return Optional.ofNullable(links.get(url));
    }

    public Collection<Link> findAll(Pageable pageable) {
        return links.values();
    }

    public boolean existsByUrl(String url) {
        return links.containsKey(url);
    }

    public void deleteByUrl(String url) {
        links.remove(url);
    }
}
