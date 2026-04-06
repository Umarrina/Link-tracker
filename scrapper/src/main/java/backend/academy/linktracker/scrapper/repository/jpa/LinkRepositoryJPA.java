package backend.academy.linktracker.scrapper.repository.jpa;

import backend.academy.linktracker.scrapper.orm.entity.LinkEntity;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface LinkRepositoryJPA extends JpaRepository<LinkEntity, Long> {
    Optional<LinkEntity> findByUrl(String url);

    Boolean existsByUrl(String url);

    void deleteByUrl(LinkEntity entity);
}
