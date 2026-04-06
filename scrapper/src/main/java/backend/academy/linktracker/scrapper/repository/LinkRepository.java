package backend.academy.linktracker.scrapper.repository;

import backend.academy.linktracker.scrapper.model.Link;
import java.util.Collection;
import java.util.Optional;
import org.springframework.data.domain.Pageable;

public interface LinkRepository {
    Link save(Link link);

    Optional<Link> findByUrl(String url);

    Collection<Link> findAll(Pageable pageable);

    boolean existsByUrl(String url);

    void deleteByUrl(String url);
}
