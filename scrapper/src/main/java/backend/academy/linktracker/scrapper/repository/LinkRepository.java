package backend.academy.linktracker.scrapper.repository;

import backend.academy.linktracker.scrapper.model.Link;
import org.springframework.stereotype.Repository;
import java.util.Collection;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;

@Repository
public class LinkRepository {
    private final Map<String, Link> links = new ConcurrentHashMap<>();

    public Link save(Link link) {
        links.put(link.getUrl(), link);
        return link;
    }

    public Optional<Link> findByUrl(String url) {
        return Optional.ofNullable(links.get(url));
    }

    public Collection<Link> findAll() {
        return links.values();
    }

    public boolean existsByUrl(String url) {
        return links.containsKey(url);
    }

    public void deleteByUrl(String url) {
        links.remove(url);
    }
}
