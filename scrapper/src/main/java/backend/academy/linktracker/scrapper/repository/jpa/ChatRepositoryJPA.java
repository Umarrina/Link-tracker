package backend.academy.linktracker.scrapper.repository.jpa;

import backend.academy.linktracker.scrapper.orm.entity.ChatEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface ChatRepositoryJPA extends JpaRepository<ChatEntity, Long> {

}
